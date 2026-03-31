package com.urang.castor.service

import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class CastorSessionParserSpec :
    BehaviorSpec({
        isolationMode = IsolationMode.InstancePerLeaf

        val parser = CastorSessionParser()

        Given("a terminal output with valid session metadata") {
            val output = "Model: gemini-2.0-flash | Tokens: 1250 | Context: 4 files"

            When("parsing the output") {
                val result = parser.parse(output)

                Then("it should correctly extract model name") {
                    result.shouldNotBeNull()
                    result.model shouldBe "gemini-2.0-flash"
                }

                Then("it should correctly extract token count") {
                    result.shouldNotBeNull()
                    result.tokens shouldBe 1250L
                }

                Then("it should correctly extract file count") {
                    result.shouldNotBeNull()
                    result.files shouldBe 4
                }
            }
        }

        Given("a terminal output with extra whitespace") {
            val output = "Model:   claude-3-opus   | Tokens:  5000  | Context:  10  files"

            When("parsing the output") {
                val result = parser.parse(output)

                Then("it should trim model name") {
                    result.shouldNotBeNull()
                    result.model shouldBe "claude-3-opus"
                }

                Then("it should extract numbers correctly") {
                    result.shouldNotBeNull()
                    result.tokens shouldBe 5000L
                    result.files shouldBe 10
                }
            }
        }

        Given("a terminal output with missing fields") {
            val output = "Model: gemini-pro | Tokens: 100" // Missing context

            When("parsing the output") {
                val result = parser.parse(output)

                Then("it should return null") {
                    result.shouldBeNull()
                }
            }
        }

        Given("completely random text") {
            val output = "Welcome to Castor! Type your prompt here."

            When("parsing the output") {
                val result = parser.parse(output)

                Then("it should return null") {
                    result.shouldBeNull()
                }
            }
        }

        Given("output with different order of fields") {
            val output = "Tokens: 999 | Model: gemini-1.5-pro | Context: 1 files"
            // Note: Current regex expects specific order in find() calls,
            // but let's see if we should make it more robust.
            // Actually, the current parser.parse calls find() sequentially,
            // so it might fail if order is different depending on how regex is structured.

            When("parsing the output") {
                val result = parser.parse(output)

                Then("it should still work if fields are present anywhere") {
                    // If this fails, we should improve the parser!
                    result.shouldNotBeNull()
                    result.model shouldBe "gemini-1.5-pro"
                    result.tokens shouldBe 999L
                    result.files shouldBe 1
                }
            }
        }
    })
