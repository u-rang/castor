package com.urang.castor.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.event.DocumentEvent
import com.intellij.openapi.editor.event.DocumentListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.WindowManager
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

    fun registerStatusBarWidget(widget: CastorStatusBarWidget) {
        this.statusBarWidget = widget
    }

    /**
     * Official Spec: Register the StatusLine and attach a listener to the terminal's editor document.
     * This enables automatic updates without any commands.
     */
    fun registerStatusLine(
        statusLine: CastorStatusLine,
        editor: Editor,
    ) {
        this.statusLine = statusLine

        // Listen to document changes for real-time automatic updates
        editor.document.addDocumentListener(
            object : DocumentListener {
                override fun documentChanged(event: DocumentEvent) {
                    if (project.isDisposed) return

                    // Extract last part of the document for parsing
                    val text =
                        try {
                            val doc = event.document
                            val lineCount = doc.lineCount
                            val startLine = (lineCount - 10).coerceAtLeast(0)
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
                            updateUI(metadata.model, metadata.tokens, metadata.files)
                        }
                    }
                }
            },
            project,
        ) // Use project as disposable for now to fix compile error

        logger.info("CastorStatusLine registered and attached to terminal editor.")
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

            // Find editor to attach listener (handle 2025.3 changes safely via Reflection)
            try {
                // Try to get editor using Reflection to avoid compile-time issues
                val getEditorMethod = widget.javaClass.methods.find { it.name == "getEditor" }
                val editor = getEditorMethod?.invoke(widget) as? com.intellij.openapi.editor.Editor
                
                if (editor != null) {
                    registerStatusLine(statusLine, editor)

                    // Inject StatusLine directly into the editor's component hierarchy
                    val editorComponent = editor.component
                    editorComponent.add(statusLine, java.awt.BorderLayout.SOUTH)
                    editorComponent.revalidate()
                } else {
                    // Fallback: try to find component and add status line
                    val component = widget.component
                    component.add(statusLine, java.awt.BorderLayout.SOUTH)
                    component.revalidate()
                }
            } catch (e: Exception) {
                logger.warn("Could not attach StatusLine to terminal editor: ${e.message}")
            }

            // Execute command
            (widget as? ShellTerminalWidget)?.executeCommand(fullCommand) ?: widget.sendCommandToExecute(fullCommand)
        }
    }

    private fun updateUI(
        model: String,
        tokens: Long,
        files: Int,
    ) {
        SwingUtilities.invokeLater {
            statusLine?.updateMetadata(model, tokens, files)
            statusBarWidget?.updateStatus(model, tokens, files)
        }
    }

    companion object {
        fun getInstance(project: Project): CastorService = project.getService(CastorService::class.java)
    }
}
