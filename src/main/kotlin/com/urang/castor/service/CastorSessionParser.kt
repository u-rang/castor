package com.urang.castor.service

import com.intellij.openapi.diagnostic.Logger
import java.util.regex.Pattern

class CastorSessionParser {
    private val logger = Logger.getInstance(CastorSessionParser::class.java)

    // Patterns for each field
    private val modelPattern = Pattern.compile("Model:\\s*([^|\\n]+)")
    private val tokenPattern = Pattern.compile("Tokens:\\s*(\\d+)")
    private val filePattern = Pattern.compile("(?:Context|Files):\\s*(\\d+)")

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
                tokens = tokenMatcher.group(1).toLong()
            }

            val fileMatcher = filePattern.matcher(text)
            if (fileMatcher.find()) {
                files = fileMatcher.group(1).toInt()
            }

            // Return metadata only if at least model and tokens are found (files can be optional)
            if (model != null && tokens != null) {
                return SessionMetadata(
                    model = model,
                    tokens = tokens,
                    files = files ?: 0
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
        val files: Int
    )
}
