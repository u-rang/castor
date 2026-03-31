package com.urang.castor.service

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intellij.openapi.diagnostic.Logger
import java.io.File
import java.util.regex.Pattern

internal data class TokenUsage(
    @SerializedName("total", alternate = ["total_tokens"])
    val total: Long?,
    @SerializedName("cached", alternate = ["cached_tokens", "cache_read_tokens"])
    val cached: Long?,
)

internal data class GeminiMessage(
    val model: String?,
    val tokens: TokenUsage?,
)

internal data class GeminiSession(
    val messages: List<GeminiMessage>?,
)

data class SessionMetadata(
    val model: String? = null,
    val tokens: Long? = null,
    val context: Int? = null,
)

class CastorSessionParser {
    companion object {
        private val logger = Logger.getInstance(CastorSessionParser::class.java)

        // Patterns for metadata - Compiled once
        private val modelPattern = Pattern.compile("(?i)(?:Model|🤖|Mdl)\\s*:?\\s*([^\\n]+)")
        private val tokenPattern = Pattern.compile("(?i)(?:Tokens?|Input|Total|Usage|Tkn|💎)\\s*:?\\s*([\\d,.]+([kmb])?)")
        private val contextPattern = Pattern.compile("(?i)(?:Context|Ctx|📦)\\s*:?\\s*[^\\n]*?(\\d+)%")
    }

    private val gson = Gson()

    fun parse(text: String): SessionMetadata? {
        if (text.isBlank()) return null

        try {
            var model: String? = null
            var tokens: Long? = null
            var context: Int? = null

            // 1. Extract Model
            val modelMatcher = modelPattern.matcher(text)
            if (modelMatcher.find()) {
                val rawModel = modelMatcher.group(1)
                // Clean model string from remaining labels if they were part of the group
                model =
                    rawModel
                        .split("|")[0]
                        .replace("(?i)Model\\s*:?".toRegex(), "")
                        .replace("(?i)Mdl\\s*:?".toRegex(), "")
                        .trim()
            }

            // 2. Extract Tokens
            val tokenMatcher = tokenPattern.matcher(text)
            if (tokenMatcher.find()) {
                tokens = parseTokenString(tokenMatcher.group(1).replace(",", "").lowercase())
            }

            // 3. Extract Context
            val contextMatcher = contextPattern.matcher(text)
            if (contextMatcher.find()) {
                context = contextMatcher.group(1).toIntOrNull()
            }

            if (model != null || tokens != null) {
                return SessionMetadata(model, tokens, context)
            }
        } catch (e: Exception) {
            logger.debug("Failed to parse metadata from terminal layout", e)
        }
        return null
    }

    private fun parseTokenString(str: String): Long? =
        try {
            when {
                str.endsWith("k") -> (str.removeSuffix("k").toDouble() * 1000).toLong()
                str.endsWith("m") -> (str.removeSuffix("m").toDouble() * 1000000).toLong()
                else -> str.toLongOrNull()
            }
        } catch (e: Exception) {
            null
        }

    fun parseSessionJson(file: File): SessionMetadata? {
        if (!file.exists()) return null
        return try {
            val content = file.readText()
            val session =
                try {
                    gson.fromJson(content, GeminiSession::class.java)
                } catch (e: Exception) {
                    null
                } ?: return null

            val lastTurn = session.messages?.lastOrNull { it.tokens != null }
            if (lastTurn != null) {
                val tokens = lastTurn.tokens!!
                SessionMetadata(
                    model = lastTurn.model ?: "Gemini",
                    tokens = tokens.total ?: 0L,
                    context =
                        if (tokens.cached != null && tokens.total != null && tokens.total > 0) {
                            ((tokens.cached.toDouble() / tokens.total.toDouble()) * 100).toInt()
                        } else {
                            0
                        },
                )
            } else {
                null
            }
        } catch (e: Exception) {
            logger.warn("Failed to parse session JSON: ${file.absolutePath}", e)
            null
        }
    }
}
