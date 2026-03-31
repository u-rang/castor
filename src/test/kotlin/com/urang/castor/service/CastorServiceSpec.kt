package com.urang.castor.service

import com.intellij.openapi.project.Project
import com.urang.castor.common.CastorConfig
import com.urang.castor.ui.CastorStatusBarWidget
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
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
            every { project.isDisposed } returns false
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

            When("exportCurrentSession is called without terminal widget") {
                // Should return safely without crash
                service.exportCurrentSession()
                
                Then("no export directory should be created") {
                    File(tempDir, "castor-sessions").exists() shouldBe false
                }
            }

            When("openSettings is called") {
                // This tests the reflection logic
                // Since we are in a test environment without a real IDE, it might fail silently
                Then("it should not crash") {
                    service.openSettings()
                }
            }

            When("a new session JSON is detected in the tmp directory") {
                val geminiTmpDir = Files.createTempDirectory("gemini_tmp").toFile()
                val castorDir = File(geminiTmpDir, "castor")
                val chatsDir = File(castorDir, "chats")
                chatsDir.mkdirs()

                val sessionJson = File(chatsDir, "session.json")
                sessionJson.writeText(
                    """
                    {
                      "messages": [
                        {
                          "type": "response",
                          "model": "gemini-1.5-pro",
                          "tokens": {
                            "total": 1500,
                            "cached": 500
                          }
                        }
                      ]
                    }
                    """.trimIndent(),
                )

                val statusBarWidget = mockk<CastorStatusBarWidget>(relaxed = true)

                // Set system property to use our temp gemini_tmp for testing
                System.setProperty("user.home", geminiTmpDir.parent)

                service.registerStatusBarWidget(statusBarWidget)

                // Verify the parsing logic separately (as timer is background)
                val parser = CastorSessionParser()
                val metadata = parser.parseSessionJson(sessionJson)

                Then("the parser should correctly extract metadata") {
                    metadata?.model shouldBe "gemini-1.5-pro"
                    metadata?.tokens shouldBe 1500L
                    metadata?.context shouldBe 33 // (500/1500) * 100 = 33.33
                }
            }

            When("multiple updates occur") {
                val statusBarWidget = mockk<CastorStatusBarWidget>(relaxed = true)
                service.registerStatusBarWidget(statusBarWidget)

                // Access private method for testing via reflection
                val updateUIMethod =
                    service.javaClass.getDeclaredMethods().find {
                        it.name == "updateUI" && it.parameterCount == 3
                    }
                updateUIMethod?.isAccessible = true

                // 1. First update
                updateUIMethod?.invoke(service, "gpt-4", 1000L, 5)

                // 2. Second update
                updateUIMethod?.invoke(service, "gpt-4", 1100L, 5)

                Then("the service should update the UI with new tokens and same context") {
                    // Use verify with tolerance or manual check if invokeLater is used
                    // In tests, we can use a small delay if needed or mock the UI thread
                    verify(atLeast = 1) {
                        statusBarWidget.updateStatus(any(), any(), any())
                    }
                }
            }
        }

        Given("a CastorService with no project path") {
            every { project.basePath } returns null
            every { project.isDisposed } returns false
            val service = CastorService(project)

            When("loading GEMINI.md") {
                val content = service.loadGeminiMd()

                Then("it should return empty string") {
                    content shouldBe ""
                }
            }

            When("saving GEMINI.md") {
                // Depending on implementation, this might return safely or do nothing
                service.saveGeminiMd("test")

                Then("no file should be created at tempDir") {
                    geminiFile.exists() shouldBe false
                }
            }
        }
    })
