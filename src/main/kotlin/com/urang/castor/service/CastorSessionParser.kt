package com.urang.castor.service

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intellij.openapi.diagnostic.Logger
import java.io.File
import java.util.regex.Pattern

internal data class TokenUsage(
    @SerializedName("input", alternate = ["input_tokens", "prompt_tokens"])
    val input: Long?,
    @SerializedName("output", alternate = ["output_tokens", "completion_tokens"])
    val output: Long?,
    @SerializedName("total", alternate = ["total_tokens"])
    val total: Long?,
    @SerializedName("cached", alternate = ["cached_tokens", "cache_read_tokens"])
    val cached: Long?,
    @SerializedName("thoughts", alternate = ["thinking_tokens"])
    val thoughts: Long?,
)

internal data class GeminiMessage(
    val type: String?,
    val model: String?,
    val tokens: TokenUsage?,
)

internal data class GeminiSession(
    val messages: List<GeminiMessage>?,
)

data class SessionMetadata(
    val model: String? = null,
    val tokens: Long? = null,
    val files: Int? = null,
    val status: String = "Ready",
)

class CastorSessionParser {
    private val logger = Logger.getInstance(CastorSessionParser::class.java)
    private val gson = Gson()

    // Gemini CLI v0.35.3 Patterns - More flexible to match emojis and spaces
    private val modelPattern = Pattern.compile("(?i)(?:Model|🤖)\\s*:?\\s*([\\w\\s.-]+?)(?=\\s*\\||$)")
    private val tokenPattern = Pattern.compile("(?i)(?:Tokens|Input|Total)\\s*:?\\s*([\\d,.kmb]+)")
    private val contextPattern = Pattern.compile("(?i)(?:Context)\\s*:?\\s*[\\d,.kmb\\s/]+\\((\\d+)%\\)")

    // Status Patterns
    private val thinkingPattern = Pattern.compile("(?i)(?:Thinking|This is taking a bit longer|esc to cancel)")
    private val processingPattern = Pattern.compile("(?i)(?:Processing|Running tool)")
    private val promptPattern = Pattern.compile("(?:> Type your message)")

    fun parse(text: String): SessionMetadata? {
        if (text.isBlank()) return null

        try {
            var model: String? = null
            var tokens: Long? = null
            var files: Int? = null
            var status: String = "Ready"

            // 1. Detect Status from terminal text
            when {
                thinkingPattern.matcher(text).find() -> status = "Thinking..."
                processingPattern.matcher(text).find() -> status = "Processing..."
                promptPattern.matcher(text).find() -> status = "Ready"
            }

            // 2. Extract Model
            val modelMatcher = modelPattern.matcher(text)
            if (modelMatcher.find()) {
                model =
                    modelMatcher
                        .group(1)
                        .trim()
                        .trimEnd('|')
                        .trim()
            }

            // 3. Extract Tokens
            val tokenMatcher = tokenPattern.matcher(text)
            if (tokenMatcher.find()) {
                val tokenStr = tokenMatcher.group(1).replace(",", "").lowercase()
                tokens = parseTokenString(tokenStr)
            }

            // 4. Extract Context Percentage as 'files'
            val contextMatcher = contextPattern.matcher(text)
            if (contextMatcher.find()) {
                files = contextMatcher.group(1).toIntOrNull()
            }

            if (model != null || tokens != null || status != "Ready") {
                return SessionMetadata(
                    model = model,
                    tokens = tokens,
                    files = files,
                    status = status,
                )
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
            val session = gson.fromJson(content, GeminiSession::class.java)
            val lastTurn = session.messages?.lastOrNull { it.tokens != null }
            if (lastTurn != null) {
                val tokens = lastTurn.tokens!!
                SessionMetadata(
                    model = lastTurn.model ?: "Gemini",
                    tokens = tokens.total ?: 0L,
                    files =
                        if (tokens.cached != null && tokens.total != null && tokens.total > 0) {
                            ((tokens.cached.toDouble() / tokens.total.toDouble()) * 100).toInt()
                        } else {
                            0
                        },
                    status = "Ready",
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
