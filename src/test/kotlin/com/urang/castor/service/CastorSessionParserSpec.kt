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

        Given("a valid JSON state file") {
            val tempFile = Files.createTempFile("gemini-state", ".json").toFile()
            tempFile.writeText(
                """
                {
                    "model": "gemini-2.0-flash",
                    "total_tokens": 1500,
                    "context_files": 5
                }
                """.trimIndent(),
            )

            When("parsing the JSON state file") {
                val result = parser.parseJsonState(tempFile)

                Then("it should correctly extract all metadata") {
                    result.shouldNotBeNull()
                    result.model shouldBe "gemini-2.0-flash"
                    result.tokens shouldBe 1500L
                    result.files shouldBe 5
                }
            }

            tempFile.delete()
        }

        Given("a JSON state file with missing optional fields") {
            val tempFile = Files.createTempFile("gemini-state-minimal", ".json").toFile()
            tempFile.writeText(
                """
                {
                    "model": "gemini-pro",
                    "total_tokens": 100
                }
                """.trimIndent(),
            )

            When("parsing the JSON state file") {
                val result = parser.parseJsonState(tempFile)

                Then("it should use default values for missing fields") {
                    result.shouldNotBeNull()
                    result.model shouldBe "gemini-pro"
                    result.tokens shouldBe 100L
                    result.files shouldBe 0
                }
            }

            tempFile.delete()
        }

        Given("a non-existent file") {
            val nonExistentFile = File("/tmp/this-file-does-not-exist-12345.json")

            When("parsing the file") {
                val result = parser.parseJsonState(nonExistentFile)

                Then("it should return null") {
                    result.shouldBeNull()
                }
            }
        }

        Given("an invalid JSON content") {
            val tempFile = Files.createTempFile("gemini-invalid", ".json").toFile()
            tempFile.writeText("This is not JSON")

            When("parsing the invalid JSON file") {
                val result = parser.parseJsonState(tempFile)

                Then("it should return null and not crash") {
                    result.shouldBeNull()
                }
            }

            tempFile.delete()
        }
    })
