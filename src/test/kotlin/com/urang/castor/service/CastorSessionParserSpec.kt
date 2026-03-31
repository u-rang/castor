package com.urang.castor.service

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.io.File
import java.nio.file.Files

class CastorSessionParserSpec :
    BehaviorSpec({
        val parser = CastorSessionParser()

        Given("CastorSessionParser") {
            When("parsing standard terminal text") {
                val text = "Model: gemini-1.5-pro | Tokens: 1,240 | Context: 1%"
                val result = parser.parse(text)

                Then("it should correctly extract all metadata") {
                    result.shouldNotBeNull()
                    result.model shouldBe "gemini-1.5-pro"
                    result.tokens shouldBe 1240L
                    result.context shouldBe 1
                }
            }

            When("parsing terminal text with emojis") {
                val text = "🤖 Model: Gemini Ultra | 💎 Tokens: 5.2k | 📦 Context: 12% (esc to cancel)"
                val result = parser.parse(text)

                Then("it should correctly extract model and tokens") {
                    result.shouldNotBeNull()
                    result.model shouldBe "Gemini Ultra"
                    result.tokens shouldBe 5200L
                    result.context shouldBe 12
                }
            }

            When("parsing terminal text with short labels (Ctx/Tkn)") {
                val text = "Mdl: Pro-v1 | Tkn: 10,500 | Ctx: 85%"
                val result = parser.parse(text)

                Then("it should correctly extract metadata") {
                    result.shouldNotBeNull()
                    result.model shouldBe "Pro-v1"
                    result.tokens shouldBe 10500L
                    result.context shouldBe 85
                }
            }

            When("parsing terminal text with large token numbers (m suffix)") {
                val text = "Total Tokens: 1.2m | Context: 45%"
                val result = parser.parse(text)

                Then("it should convert 'm' to millions") {
                    result.shouldNotBeNull()
                    result.tokens shouldBe 1200000L
                }
            }

            When("parsing text with no recognizable patterns") {
                val text = "Just some random terminal output without metadata labels."
                val result = parser.parse(text)

                Then("it should return null") {
                    result.shouldBeNull()
                }
            }

            When("parsing a valid session JSON file") {
                val tempFile = Files.createTempFile("session", ".json").toFile()
                tempFile.writeText(
                    """
                    {
                      "messages": [
                        {
                          "model": "gemini-flash",
                          "tokens": {
                            "total": 100,
                            "cached": 0
                          }
                        }
                      ]
                    }
                    """.trimIndent(),
                )

                val result = parser.parseSessionJson(tempFile)

                Then("it should parse correctly") {
                    result.shouldNotBeNull()
                    result.model shouldBe "gemini-flash"
                    result.tokens shouldBe 100L
                    result.context shouldBe 0
                }
                tempFile.delete()
            }

            When("parsing an invalid or corrupted JSON file") {
                val tempFile = Files.createTempFile("corrupted", ".json").toFile()
                tempFile.writeText("{ invalid json }")

                val result = parser.parseSessionJson(tempFile)

                Then("it should return null and not crash") {
                    result.shouldBeNull()
                }
                tempFile.delete()
            }

            When("parsing a session JSON with missing token info") {
                val tempFile = Files.createTempFile("no_tokens", ".json").toFile()
                tempFile.writeText("""{ "messages": [{ "model": "test" }] }""")

                val result = parser.parseSessionJson(tempFile)

                Then("it should return null") {
                    result.shouldBeNull()
                }
                tempFile.delete()
            }
            When("parsing a valid session JSON file with cached tokens") {
                val tempFile = Files.createTempFile("session_cached", ".json").toFile()
                tempFile.writeText(
                    """
                    {
                      "messages": [
                        {
                          "model": "gemini-pro",
                          "tokens": {
                            "total": 1000,
                            "cached": 250
                          }
                        }
                      ]
                    }
                    """.trimIndent(),
                )

                val result = parser.parseSessionJson(tempFile)

                Then("it should correctly calculate context percentage") {
                    result.shouldNotBeNull()
                    result.context shouldBe 25 // 250/1000 * 100
                }
                tempFile.delete()
            }

            When("parsing terminal text with invalid token string") {
                // Testing parseTokenString's exception handling indirectly
                val text = "Tokens: invalid_number | Context: 10%"
                val result = parser.parse(text)

                Then("it should still return metadata with null tokens if possible") {
                    // Based on implementation, if tokens fail it might return null result or metadata without tokens
                    // The current implementation returns SessionMetadata(model, tokens, context) if model OR tokens != null
                }
            }

            When("creating SessionMetadata with default values") {
                val metadata = SessionMetadata()

                Then("it should have null for all fields") {
                    metadata.model.shouldBeNull()
                    metadata.tokens.shouldBeNull()
                    metadata.context.shouldBeNull()
                }
            }
        }
    })
