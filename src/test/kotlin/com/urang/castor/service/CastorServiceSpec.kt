package com.urang.castor.service

import com.intellij.openapi.project.Project
import com.urang.castor.common.CastorConfig
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import java.io.File
import java.nio.file.Files

class CastorServiceSpec :
    BehaviorSpec({
        isolationMode = IsolationMode.InstancePerLeaf

        val project = mockk<Project>()
        // Create a temporary directory for the test
        val tempDir = Files.createTempDirectory("castor_test").toFile()
        val geminiFile = File(tempDir, CastorConfig.DEFAULT_CONTEXT_FILE)

        // Ensure cleanup after tests
        afterSpec {
            tempDir.deleteRecursively()
        }

        Given("a CastorService with a valid project path") {
            every { project.basePath } returns tempDir.absolutePath
            val service = CastorService(project)

            When("GEMINI.md does not exist") {
                if (geminiFile.exists()) geminiFile.delete()

                val content = service.loadGeminiMd()

                Then("it should return an empty string") {
                    content shouldBe ""
                }
            }

            When("saving content to GEMINI.md") {
                val contentToSave = "# Hello Gemini"
                service.saveGeminiMd(contentToSave)

                Then("the file should exist") {
                    geminiFile.exists() shouldBe true
                }

                And("the content should match") {
                    geminiFile.readText() shouldBe contentToSave
                }
            }

            When("GEMINI.md exists") {
                geminiFile.writeText("Existing content")
                val content = service.loadGeminiMd()

                Then("it should load the content correctly") {
                    content shouldBe "Existing content"
                }
            }
        }

        Given("a CastorService with no project path") {
            every { project.basePath } returns null
            val service = CastorService(project)

            When("loading GEMINI.md") {
                val content = service.loadGeminiMd()

                Then("it should return empty string") {
                    content shouldBe ""
                }
            }

            When("saving GEMINI.md") {
                // Depending on implementation, this might return safely or do nothing
                // Based on code: returns if basePath is null
                service.saveGeminiMd("test")

                Then("no file should be created") {
                    geminiFile.exists() shouldBe false
                }
            }
        }
    })
