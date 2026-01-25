package com.urang.castor.ui

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import java.awt.Color

class CastorThemeSpec :
    BehaviorSpec({

        Given("CastorTheme object") {

            When("accessing available themes") {
                val themes = CastorTheme.AVAILABLE_THEMES

                Then("it should not be empty") {
                    themes.isEmpty() shouldBe false
                }

                // Assuming 'macchiato' is in the properties file based on constants
                And("it should contain default themes") {
                    themes shouldContain "macchiato"
                }
            }

            When("getting colors for a valid theme") {
                // Using a known theme or default
                val (base, text) = CastorTheme.getThemeColors("macchiato")

                Then("it should return valid colors") {
                    base shouldBe Color.decode("#24273a")
                    text shouldBe Color.decode("#cad3f5")
                }
            }

            When("getting colors for an invalid theme") {
                val (base, text) = CastorTheme.getThemeColors("non_existent_theme")

                Then("it should fallback to default theme colors") {
                    // Default is macchiato
                    base shouldBe Color.decode("#24273a")
                    text shouldBe Color.decode("#cad3f5")
                }
            }
        }
    })
