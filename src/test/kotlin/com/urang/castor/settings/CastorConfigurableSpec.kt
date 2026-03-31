package com.urang.castor.settings

import com.intellij.openapi.application.Application
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll

class CastorConfigurableSpec :
    BehaviorSpec({
        isolationMode = IsolationMode.InstancePerLeaf

        val project = mockk<Project>(relaxed = true)
        val application = mockk<Application>(relaxed = true)
        val settings = CastorSettingsState()

        mockkStatic(ApplicationManager::class)
        every { ApplicationManager.getApplication() } returns application
        every { application.getService(CastorSettingsState::class.java) } returns settings

        val configurable = CastorConfigurable(project)

        afterSpec {
            unmockkAll()
        }

        Given("a CastorConfigurable") {
            When("creating the component") {
                val panel = configurable.createComponent()

                Then("it should return a non-null JPanel") {
                    panel.shouldNotBe(null)
                    configurable.getDisplayName() shouldBe "Castor (Gemini CLI)"
                }
            }

            When("checking isModified") {
                configurable.createComponent()
                settings.geminiExecutablePath = "old/path"

                Then("it should return false if not modified") {
                    configurable.reset()
                    configurable.isModified() shouldBe false
                }

                Then("it should return true if modified") {
                    configurable.reset()
                    // Manually update field (would happen via UI in real IDE)
                    val field = configurable.javaClass.getDeclaredField("geminiExecutableField")
                    field.isAccessible = true
                    val textField = field.get(configurable) as javax.swing.JTextField
                    textField.text = "new/path"

                    configurable.isModified() shouldBe true
                }
            }

            When("applying settings") {
                configurable.createComponent()
                val field = configurable.javaClass.getDeclaredField("geminiExecutableField")
                field.isAccessible = true
                val textField = field.get(configurable) as javax.swing.JTextField
                textField.text = "applied/path"

                configurable.apply()

                Then("the settings state should be updated") {
                    settings.geminiExecutablePath shouldBe "applied/path"
                }
            }

            When("disposing UI resources") {
                configurable.disposeUIResources()

                Then("it should not crash") {
                    // Safety check
                }
            }
        }
    })
