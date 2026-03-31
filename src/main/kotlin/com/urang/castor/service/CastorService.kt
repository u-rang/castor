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
import com.urang.castor.ui.CastorStatusLine
import org.jetbrains.plugins.terminal.ShellTerminalWidget
import org.jetbrains.plugins.terminal.TerminalToolWindowManager
import java.io.File
import javax.swing.SwingUtilities

@Service(Service.Level.PROJECT)
class CastorService(
    private val project: Project,
) {
    private val logger = Logger.getInstance(CastorService::class.java)
    private var statusLine: CastorStatusLine? = null
    private var statusBarWidget: CastorStatusBarWidget? = null
    private val sessionParser = CastorSessionParser()

    // State tracking to prevent incomplete terminal parsing from overwriting valid session data
    private var currentModel: String = "Gemini"
    private var currentTokens: Long = 0L
    private var currentFiles: Int = 0
    private var currentStatus: String = "Ready"

    private var monitoringTimer: java.util.Timer? = null

    fun registerStatusBarWidget(widget: CastorStatusBarWidget) {
        this.statusBarWidget = widget
    }

    /**
     * Start background monitoring of session JSON files.
     * This runs independently of the terminal editor.
     */
    fun startSessionMonitoring() {
        monitoringTimer?.cancel()
        val timer = java.util.Timer("CastorSessionMonitor", true)
        monitoringTimer = timer

        val userHome = System.getProperty("user.home")
        val geminiTmpDir = File(userHome, ".gemini/tmp")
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
                        val files = currentChatsDir.listFiles { f -> f.extension == "json" }
                        val latestFile = files?.maxByOrNull { it.lastModified() }

                        if (latestFile != null && latestFile.lastModified() > lastTimestamp) {
                            lastTimestamp = latestFile.lastModified()
                            val metadata = sessionParser.parseSessionJson(latestFile)
                            if (metadata != null) {
                                // Important: Don't overwrite "Thinking..." status from terminal listener
                                updateUI(
                                    model = metadata.model ?: currentModel,
                                    tokens = metadata.tokens ?: currentTokens,
                                    files = metadata.files ?: currentFiles,
                                    status = if (currentStatus.contains("Thinking")) currentStatus else metadata.status,
                                )
                            }
                        }
                    } catch (e: Exception) {
                        // Silent
                    }
                }
            },
            1000,
            2000,
        )
    }

    /**
     * Official Spec: Register the StatusLine and attach a listener to the terminal's editor document.
     */
    fun registerStatusLine(
        statusLine: CastorStatusLine,
        editor: Editor,
    ) {
        this.statusLine = statusLine

        editor.document.addDocumentListener(
            object : DocumentListener {
                override fun documentChanged(event: DocumentEvent) {
                    if (project.isDisposed) return

                    val text =
                        try {
                            val doc = event.document
                            val lineCount = doc.lineCount
                            val startLine = (lineCount - 20).coerceAtLeast(0)
                            val startOffset = doc.getLineStartOffset(startLine)
                            doc.getText(
                                com.intellij.openapi.util
                                    .TextRange(startOffset, doc.textLength),
                            )
                        } catch (e: Exception) {
                            ""
                        }

                    if (text.isNotBlank()) {
                        val metadata = sessionParser.parse(text)
                        if (metadata != null) {
                            updateUI(
                                model = metadata.model ?: currentModel,
                                tokens = metadata.tokens ?: currentTokens,
                                files = metadata.files ?: currentFiles,
                                status = metadata.status,
                            )
                        }
                    }
                }
            },
            project,
        )

        logger.info("CastorStatusLine registered with terminal listener.")
    }

    fun loadGeminiMd(): String =
        File(project.basePath ?: "", CastorConfig.DEFAULT_CONTEXT_FILE).let {
            if (it.exists()) it.readText() else ""
        }

    fun saveGeminiMd(content: String) {
        File(project.basePath ?: "", CastorConfig.DEFAULT_CONTEXT_FILE).writeText(content)
    }

    fun openCastorTerminal() {
        val terminalManager = TerminalToolWindowManager.getInstance(project)
        val workingDir = project.basePath ?: System.getProperty("user.home")
        val settings = CastorSettingsState.instance
        val fullCommand = settings.geminiExecutablePath.ifBlank { CastorConfig.DEFAULT_CLI_COMMAND } + " " + settings.shellOptions

        // Create terminal widget
        val widget = terminalManager.createShellWidget(workingDir, CastorConfig.TERMINAL_TAB_NAME, true, true)

        // Add StatusLine to the terminal component
        SwingUtilities.invokeLater {
            val statusLine = CastorStatusLine(project)
            this.statusLine = statusLine

            val component = widget.component

            // Find editor using multiple strategies for 2025.3+
            val editor =
                try {
                    val methods = widget.javaClass.methods
                    val getEditorMethod = methods.find { it.name == "getEditor" }
                    val getTerminalPanelMethod = methods.find { it.name == "getTerminalPanel" }

                    (getEditorMethod?.invoke(widget) as? com.intellij.openapi.editor.Editor)
                        ?: (
                            getTerminalPanelMethod?.invoke(widget)?.let { panel ->
                                panel.javaClass.methods
                                    .find { it.name == "getEditor" }
                                    ?.invoke(panel)
                            } as? com.intellij.openapi.editor.Editor
                        )
                } catch (e: Exception) {
                    null
                }

            // Always start JSON monitoring
            startSessionMonitoring()

            if (editor != null) {
                registerStatusLine(statusLine, editor)
            } else {
                logger.warn("Could not find terminal editor. Falling back to JSON monitoring.")
            }

            // Ensure we use a BorderLayout wrapper if possible, or add directly
            val parent = component.parent
            if (parent != null) {
                val wrapper = javax.swing.JPanel(java.awt.BorderLayout())
                parent.remove(component)
                wrapper.add(component, java.awt.BorderLayout.CENTER)
                wrapper.add(statusLine, java.awt.BorderLayout.SOUTH)
                parent.add(wrapper)
                parent.revalidate()
                parent.repaint()
            } else {
                // Try adding directly to the widget component
                if (component is javax.swing.JComponent) {
                    component.layout = java.awt.BorderLayout()
                    component.add(statusLine, java.awt.BorderLayout.SOUTH)
                    component.revalidate()
                }
            }

            // Initial UI sync
            updateUI(currentModel, currentTokens, currentFiles, currentStatus)

            // Execute command
            (widget as? ShellTerminalWidget)?.executeCommand(fullCommand) ?: widget.sendCommandToExecute(fullCommand)
        }
    }

    private fun updateUI(
        model: String,
        tokens: Long,
        files: Int,
        status: String = "Active",
    ) {
        // Save current state
        this.currentModel = model
        this.currentTokens = tokens
        this.currentFiles = files
        this.currentStatus = status

        SwingUtilities.invokeLater {
            statusLine?.updateMetadata(model, tokens, files, status)
            statusBarWidget?.updateStatus(model, tokens, files)
        }
    }

    companion object {
        fun getInstance(project: Project): CastorService = project.getService(CastorService::class.java)
    }
}
