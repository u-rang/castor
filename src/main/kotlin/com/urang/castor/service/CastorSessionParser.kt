package com.urang.castor.service

import com.intellij.openapi.diagnostic.Logger
import java.util.regex.Pattern

class CastorSessionParser {
    private val logger = Logger.getInstance(CastorSessionParser::class.java)

    // Patterns to capture model, tokens, and files from any text output
    // Example: "Gemini 2.0 Pro (1,234 tokens, 5 files)" or "Model: ... Tokens: ..."
    private val modelPattern = Pattern.compile("(?i)(?:Model|Using):\\s*([^|\\n\\(]+)")
    private val tokenPattern = Pattern.compile("(?i)(\\d?[\\d,]+)\\s*tokens")
    private val filePattern = Pattern.compile("(?i)(\\d+)\\s*(?:files|context)")

    fun parse(text: String): SessionMetadata? {
        if (text.isBlank()) return null

        try {
            var model: String? = null
            var tokens: Long? = null
            var files: Int? = null

            val modelMatcher = modelPattern.matcher(text)
            if (modelMatcher.find()) {
                model = modelMatcher.group(1).trim()
            }

            val tokenMatcher = tokenPattern.matcher(text)
            if (tokenMatcher.find()) {
                tokens = tokenMatcher.group(1).replace(",", "").toLong()
            }

            val fileMatcher = filePattern.matcher(text)
            if (fileMatcher.find()) {
                files = fileMatcher.group(1).toInt()
            }

            // At least tokens or model should be found to consider it a valid update
            if (model != null || tokens != null) {
                return SessionMetadata(
                    model = model ?: "Gemini",
                    tokens = tokens ?: 0L,
                    files = files ?: 0,
                )
            }
        } catch (e: Exception) {
            logger.debug("Failed to parse metadata from text: $text", e)
        }
        return null
    }

    data class SessionMetadata(
        val model: String,
        val tokens: Long,
        val files: Int,
    )
}
