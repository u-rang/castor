package com.urang.castor.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.event.DocumentEvent
import com.intellij.openapi.editor.event.DocumentListener
import com.intellij.openapi.project.Project
import com.urang.castor.common.CastorConfig
import com.urang.castor.settings.CastorSettingsState
import com.urang.castor.ui.CastorStatusBarWidget
import org.jetbrains.plugins.terminal.ShellTerminalWidget
import org.jetbrains.plugins.terminal.TerminalToolWindowManager
import java.io.File
import javax.swing.SwingUtilities

@Service(Service.Level.PROJECT)
class CastorService(
    private val project: Project,
) {
    private val logger = Logger.getInstance(CastorService::class.java)
    private var statusBarWidget: CastorStatusBarWidget? = null
    private val sessionParser = CastorSessionParser()

    // State tracking to prevent incomplete terminal parsing from overwriting valid session data
    private var currentModel: String = "Gemini"
    private var currentTokens: Long = 0L
    private var currentContext: Int = 0

    private var currentWidget: ShellTerminalWidget? = null

    fun registerStatusBarWidget(widget: CastorStatusBarWidget) {
        this.statusBarWidget = widget
    }

    fun cancelCurrentOperation() {
        currentWidget?.executeCommand("\u001B") // Send ESC key code
        logger.info("Sent ESC to terminal to cancel operation.")
    }

    fun openSettings() {
        try {
            // Using reflection to avoid unresolved reference at compile time for different SDK versions
            val utilClass = Class.forName("com.intellij.openapi.options.ShowSettingsUtil")
            val instance = utilClass.getDeclaredMethod("getInstance").invoke(null)
            utilClass.methods
                .find {
                    it.name == "showSettings" &&
                        it.parameterCount == 2 &&
                        it.parameterTypes[1] == String::class.java
                }?.invoke(instance, project, "Castor: Gemini CLI")
        } catch (e: Exception) {
            logger.warn("Could not open settings via reflection: ${e.message}")
        }
    }

    /**
     * Start background monitoring of session JSON files.
     * This runs independently of the terminal editor.
     */
    fun startSessionMonitoring() {
        val timer = java.util.Timer("CastorSessionMonitor", true)

        val geminiTmpDir = File(System.getProperty("user.home"), ".gemini/tmp")
        val projectBase = project.basePath ?: ""

        timer.scheduleAtFixedRate(
            object : java.util.TimerTask() {
                var lastTimestamp = 0L
                var resolvedChatsDir: File? = null

                override fun run() {
                    if (project.isDisposed) {
                        timer.cancel()
                        return
                    }
                    try {
                        if (resolvedChatsDir == null || !resolvedChatsDir!!.exists()) {
                            if (geminiTmpDir.exists()) {
                                val projectName = File(projectBase).name.ifEmpty { "castor" }
                                val candidates = listOf(projectName, projectName.lowercase(), "castor")
                                for (name in candidates) {
                                    val candidateDir = File(geminiTmpDir, name)
                                    val chatsDir = File(candidateDir, "chats")
                                    if (chatsDir.exists() && chatsDir.isDirectory) {
                                        resolvedChatsDir = chatsDir
                                        break
                                    }
                                }
                            }
                        }

                        val currentChatsDir = resolvedChatsDir ?: return
                        currentChatsDir
                            .listFiles { f -> f.extension == "json" }
                            ?.maxByOrNull { it.lastModified() }
                            ?.takeIf { it.lastModified() > lastTimestamp }
                            ?.let { file ->
                                lastTimestamp = file.lastModified()
                                sessionParser.parseSessionJson(file)?.let { metadata ->
                                    updateUI(
                                        model = metadata.model ?: currentModel,
                                        tokens = metadata.tokens ?: currentTokens,
                                        context = metadata.context ?: currentContext,
                                    )
                                }
                            }
                    } catch (e: Exception) {
                        // Silent
                    }
                }
            },
            1000, // Initial delay
            2000, // Slightly slower JSON polling to prioritize terminal
        )
    }

    /**
     * Proactive terminal buffer polling for high-fidelity status updates.
     */
    private fun startTerminalPolling() {
        val timer = java.util.Timer("CastorTerminalPolling", true)

        timer.scheduleAtFixedRate(
            object : java.util.TimerTask() {
                override fun run() {
                    val widget = currentWidget ?: return
                    if (project.isDisposed) {
                        timer.cancel()
                        return
                    }

                    try {
                        val text = extractTerminalText(widget)
                        if (text.isNotBlank()) {
                            val cleanText = text.replace("\u001B\\[[;\\d]*[A-Za-z]".toRegex(), "")
                            val metadata = sessionParser.parse(cleanText)
                            if (metadata != null) {
                                updateUI(
                                    model = metadata.model ?: currentModel,
                                    tokens = metadata.tokens ?: currentTokens,
                                    context = metadata.context ?: currentContext,
                                )
                            }
                        }
                    } catch (e: Exception) {
                        // Silent
                    }
                }
            },
            500,
            500, // Fast polling for status
        )
    }

    private fun extractTerminalText(widget: ShellTerminalWidget): String =
        try {
            val terminalTextBuffer =
                widget.javaClass.methods
                    .find { it.name == "getTerminalText" || it.name == "getText" }
                    ?.invoke(widget) as? String ?: ""

            if (terminalTextBuffer.isBlank()) {
                val terminalPanel =
                    widget.javaClass.declaredFields.find { it.name.contains("terminalPanel", ignoreCase = true) }?.let {
                        it.isAccessible = true
                        it.get(widget)
                    }
                terminalPanel
                    ?.javaClass
                    ?.methods
                    ?.find { it.name.contains("getText", ignoreCase = true) }
                    ?.invoke(terminalPanel) as? String
                    ?: ""
            } else {
                terminalTextBuffer
            }
        } catch (e: Exception) {
            ""
        }

    fun exportCurrentSession() {
        val widget = currentWidget ?: return
        val text = extractTerminalText(widget)

        if (text.isBlank()) {
            SwingUtilities.invokeLater {
                com.intellij.openapi.ui.Messages
                    .showWarningDialog(project, "Could not extract terminal text for export.", "Export Failed")
            }
            return
        }

        val timestamp = java.text.SimpleDateFormat("yyyyMMdd_HHmm").format(java.util.Date())
        val exportDir = File(project.basePath ?: "", "castor-sessions")
        if (!exportDir.exists()) exportDir.mkdirs()

        val exportFile = File(exportDir, "session_$timestamp.md")
        val cleanText = text.replace("\u001B\\[[;\\d]*[A-Za-z]".toRegex(), "") // Clean ANSI for MD
        exportFile.writeText("# Gemini Session Export - $timestamp\n\n```text\n$cleanText\n```")

        SwingUtilities.invokeLater {
            com.intellij.openapi.ui.Messages.showInfoMessage(
                project,
                "Session exported to: castor-sessions/${exportFile.name}",
                "Export Successful",
            )
        }
    }

    fun loadGeminiMd(): String =
        project.basePath?.let { basePath ->
            File(basePath, CastorConfig.DEFAULT_CONTEXT_FILE).let {
                if (it.exists()) it.readText() else ""
            }
        } ?: ""

    fun saveGeminiMd(content: String) {
        project.basePath?.let { basePath ->
            File(basePath, CastorConfig.DEFAULT_CONTEXT_FILE).writeText(content)
        }
    }

    fun openCastorTerminal() {
        val terminalManager = TerminalToolWindowManager.getInstance(project)
        val workingDir = project.basePath ?: System.getProperty("user.home")
        val settings = CastorSettingsState.instance
        val fullCommand =
            settings.geminiExecutablePath.ifBlank { CastorConfig.DEFAULT_CLI_COMMAND } + " " + settings.shellOptions

        // Modern API for terminal creation (IntelliJ 2025+)
        // TerminalToolWindowManager.createShellWidget is deprecated in favor of createWidget or specific internal factory methods
        val widget =
            try {
                // In modern SDKs, use the most reliable widget creation
                terminalManager.createShellWidget(workingDir, CastorConfig.TERMINAL_TAB_NAME, true, true)
            } catch (e: Exception) {
                logger.warn("Terminal creation failed: ${e.message}")
                return
            }
        if (widget is ShellTerminalWidget) {
            this.currentWidget = widget

            // Register document listener if possible to trigger updates
            try {
                val methods = widget.javaClass.methods
                val getEditorMethod = methods.find { it.name == "getEditor" }
                val editor = getEditorMethod?.invoke(widget) as? Editor
                editor?.document?.addDocumentListener(
                    object : DocumentListener {
                        override fun documentChanged(event: DocumentEvent) {
                            if (project.isDisposed) return
                            val doc = event.document
                            val startOffset = (doc.textLength - 2000).coerceAtLeast(0)
                            val text =
                                doc.getText(
                                    com.intellij.openapi.util
                                        .TextRange(startOffset, doc.textLength),
                                )
                            val cleanText = text.replace("\u001B\\[[;\\d]*[A-Za-z]".toRegex(), "")
                            val metadata = sessionParser.parse(cleanText)
                            if (metadata != null) {
                                updateUI(
                                    model = metadata.model ?: currentModel,
                                    tokens = metadata.tokens ?: currentTokens,
                                    context = metadata.context ?: currentContext,
                                )
                            }
                        }
                    },
                    project,
                )
            } catch (e: Exception) {
                logger.warn("Could not attach document listener to terminal: ${e.message}")
            }
        }

        // Always start JSON monitoring and Terminal polling
        startSessionMonitoring()
        startTerminalPolling()

        // Initial UI sync
        updateUI(currentModel, currentTokens, currentContext)

        // Execute command
        (widget as? ShellTerminalWidget)?.executeCommand(fullCommand) ?: widget.sendCommandToExecute(fullCommand)
    }

    private fun updateUI(
        model: String,
        tokens: Long,
        context: Int,
    ) {
        // Save current state
        this.currentModel = model
        this.currentTokens = tokens
        this.currentContext = context

        SwingUtilities.invokeLater {
            statusBarWidget?.updateStatus(currentModel, currentTokens, currentContext)
        }
    }

    companion object {
        fun getInstance(project: Project): CastorService = project.getService(CastorService::class.java)
    }
}
