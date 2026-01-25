package com.urang.castor.ui

import com.intellij.openapi.diagnostic.Logger
import com.intellij.ui.JBColor
import com.urang.castor.common.CastorConstants
import java.awt.Color
import java.util.Properties

object CastorTheme {
    private val logger = Logger.getInstance(CastorTheme::class.java)
    private val properties = Properties()

    val AVAILABLE_THEMES: List<String>

    init {
        try {
            CastorTheme::class.java.getResourceAsStream(CastorConstants.THEME_RESOURCE_PATH)?.use {
                properties.load(it)
            }
        } catch (e: Exception) {
            logger.error("Failed to load castor-theme.properties", e)
        }

        AVAILABLE_THEMES =
            properties
                .stringPropertyNames()
                .filter { it.startsWith("theme.") && it.endsWith(".base") }
                .map { it.substringAfter("theme.").substringBefore(".base") }
                .distinct()
                .sorted()
    }

    fun getThemeColors(theme: String): Pair<Color, Color> {
        val themeKey =
            if (AVAILABLE_THEMES.contains(theme)) {
                theme
            } else {
                CastorConstants.DEFAULT_THEME_KEY
            }
        val baseHex = properties.getProperty("theme.$themeKey.base", CastorConstants.DEFAULT_BASE_HEX)
        val textHex = properties.getProperty("theme.$themeKey.text", CastorConstants.DEFAULT_TEXT_HEX)

        return Pair(parseColor(baseHex), parseColor(textHex))
    }

    private fun parseColor(hex: String): Color =
        try {
            Color.decode(hex)
        } catch (_: NumberFormatException) {
            JBColor.GRAY
        }
}
