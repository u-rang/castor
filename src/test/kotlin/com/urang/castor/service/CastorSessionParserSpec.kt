package com.urang.castor.service

import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.io.File
import java.nio.file.Files

class CastorSessionParserSpec :
    BehaviorSpec({
        isolationMode = IsolationMode.InstancePerLeaf

        val parser = CastorSessionParser()

        Given("Gemini CLI 0.35.3 output strings") {
            When("parsing a modern Footer line") {
                val text = "🤖 Gemini 1.5 Pro | Input: 1,240 | Output: 450 | Context: 1.2k / 128k (1%) | ⏱️ 1.2s"
                val result = parser.parse(text)

                Then("it should extract model and max token correctly") {
                    result.shouldNotBeNull()
                    result.model shouldBe "Gemini 1.5 Pro"
                    result.tokens shouldBe 1240L
                    result.context shouldBe 1
                }
            }

            When("parsing a Stats block") {
                val text =
                    """
                    Stats:
                      Tokens:
                        Input: 4,256
                        Output: 892
                        Total: 5,148
                    """.trimIndent()
                val result = parser.parse(text)

                Then("it should extract the total tokens") {
                    result.shouldNotBeNull()
                    result.tokens shouldBe 5148L
                }
            }

            When("parsing tokens with 'k' unit") {
                val text = "Model: flash | Tokens: 1.5k | Context: (5%)"
                val result = parser.parse(text)

                Then("it should convert 'k' to thousands") {
                    result.shouldNotBeNull()
                    result.tokens shouldBe 1500L
                    result.context shouldBe 5
                }
            }
        }

        Given("a JSON state file with missing optional fields") {
            val tempFile = Files.createTempFile("gemini-state-minimal", ".json").toFile()
            tempFile.writeText(
                """
                {
                    "messages": [
                        {
                            "model": "gemini-pro",
                            "tokens": { "total": 100 }
                        }
                    ]
                }
                """.trimIndent(),
            )

            When("parsing the JSON state file") {
                val result = parser.parseSessionJson(tempFile)

                Then("it should use default values for missing fields") {
                    result.shouldNotBeNull()
                    result.model shouldBe "gemini-pro"
                    result.tokens shouldBe 100L
                    result.context shouldBe 0
                }
            }

            tempFile.delete()
        }

        Given("a non-existent file") {
            val nonExistentFile = File("/tmp/this-file-does-not-exist-12345.json")

            When("parsing the file") {
                val result = parser.parseSessionJson(nonExistentFile)

                Then("it should return null") {
                    result.shouldBeNull()
                }
            }
        }

        Given("an invalid JSON content") {
            val tempFile = Files.createTempFile("gemini-invalid", ".json").toFile()
            tempFile.writeText("This is not JSON")

            When("parsing the invalid JSON file") {
                val result = parser.parseSessionJson(tempFile)

                Then("it should return null and not crash") {
                    result.shouldBeNull()
                }
            }

            tempFile.delete()
        }
    })
