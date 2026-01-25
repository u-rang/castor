package com.urang.castor.settings

import com.urang.castor.common.CastorConfig
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class CastorSettingsStateSpec :
    BehaviorSpec({
        isolationMode = IsolationMode.InstancePerLeaf

        Given("a default CastorSettingsState") {
            val settings = CastorSettingsState()

            Then("it should have default values") {
                settings.geminiExecutablePath shouldBe CastorConfig.DEFAULT_CLI_COMMAND
                settings.selectedTheme shouldBe CastorConfig.DEFAULT_THEME
                settings.shellOptions shouldBe ""
            }
        }

        Given("a populated CastorSettingsState from fixture") {
            val fixture = CastorSettingsFixture.create()
            val settings = CastorSettingsState()

            When("loading state from fixture") {
                settings.loadState(fixture)

                Then("it should match the fixture values") {
                    settings.geminiExecutablePath shouldBe "gemini-cli-test"
                    settings.shellOptions shouldBe "--verbose"
                    settings.selectedTheme shouldBe "mocha"
                }
            }
        }

        Given("a settings state") {
            val settings = CastorSettingsState()

            When("modifying values") {
                settings.geminiExecutablePath = "/usr/bin/gemini"

                Then("the state should reflect changes") {
                    settings.geminiExecutablePath shouldBe "/usr/bin/gemini"
                }

                And("getting the state") {
                    val state = settings.state
                    Then("it should return itself") {
                        state shouldBe settings
                    }
                }
            }
        }
    })
