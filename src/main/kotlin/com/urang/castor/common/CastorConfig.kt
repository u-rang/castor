package com.urang.castor.common

import com.intellij.openapi.diagnostic.Logger
import java.util.Properties

object CastorConfig {
    private val logger = Logger.getInstance(CastorConfig::class.java)
    private val properties = Properties()

    init {
        try {
            CastorConfig::class.java.getResourceAsStream(CastorConstants.RESOURCE_PATH)?.use {
                properties.load(it)
            }
        } catch (e: Exception) {
            logger.warn("Failed to load castor.properties, using defaults", e)
        }
    }

    val DEFAULT_CLI_COMMAND: String
        get() = properties.getProperty("default.cli.command", "gemini")

    val DEFAULT_CONTEXT_FILE: String
        get() = properties.getProperty("default.context.file", "GEMINI.md")

    val DEFAULT_THEME: String
        get() = properties.getProperty("default.theme", "macchiato")

    val TERMINAL_TAB_NAME: String
        get() = properties.getProperty("terminal.tab.name", "Gemini CLI")
}
