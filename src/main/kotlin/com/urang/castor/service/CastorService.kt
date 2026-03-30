package com.urang.castor.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.urang.castor.common.CastorConfig
import com.urang.castor.settings.CastorSettingsState
import org.jetbrains.plugins.terminal.ShellTerminalWidget
import org.jetbrains.plugins.terminal.TerminalToolWindowManager
import java.io.File
import java.io.IOException

@Service(Service.Level.PROJECT)
class CastorService(
    private val project: Project,
) {
    private val logger = Logger.getInstance(CastorService::class.java)

    fun loadGeminiMd(): String {
        val basePath = project.basePath ?: return ""
        val file = File(basePath, CastorConfig.DEFAULT_CONTEXT_FILE)
        return if (file.exists()) {
            try {
                file.readText()
            } catch (e: IOException) {
                logger.warn("Failed to load ${CastorConfig.DEFAULT_CONTEXT_FILE}", e)
                ""
            }
        } else {
            ""
        }
    }

    fun saveGeminiMd(content: String) {
        val basePath = project.basePath ?: return
        val file = File(basePath, CastorConfig.DEFAULT_CONTEXT_FILE)
        try {
            file.writeText(content)
        } catch (e: IOException) {
            logger.error("Failed to save ${CastorConfig.DEFAULT_CONTEXT_FILE}", e)
            throw e
        }
    }

    fun openCastorTerminal() {
        val terminalManager = TerminalToolWindowManager.getInstance(project)
        val workingDir = project.basePath ?: System.getProperty("user.home")
        val settings = CastorSettingsState.instance
        val command = settings.geminiExecutablePath.ifBlank { CastorConfig.DEFAULT_CLI_COMMAND }
        val options = settings.shellOptions.trim()

        val fullCommand = if (options.isNotEmpty()) "$command $options" else command

        logger.info("Opening Castor terminal with command: $fullCommand")

        val widget = terminalManager.createShellWidget(workingDir, CastorConfig.TERMINAL_TAB_NAME, true, true)
        (widget as? ShellTerminalWidget)?.executeCommand(fullCommand) ?: widget.sendCommandToExecute(fullCommand)
    }

    companion object {
        fun getInstance(project: Project): CastorService = project.getService(CastorService::class.java)
    }
}
