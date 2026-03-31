package com.urang.castor.ui

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import java.awt.Color

class CastorThemeSpec :
    BehaviorSpec({
        Given("CastorTheme") {
            When("getting theme colors for a valid theme") {
                val theme = "macchiato"
                val (base, text) = CastorTheme.getThemeColors(theme)

                Then("it should return correct colors") {
                    // Check if colors match the defaults in castor-theme.properties
                    // Base: #24273a, Text: #cad3f5
                    base shouldBe Color.decode("#24273a")
                    text shouldBe Color.decode("#cad3f5")
                }
            }

            When("getting theme colors for an invalid theme") {
                val theme = "non-existent-theme"
                val (base, text) = CastorTheme.getThemeColors(theme)

                Then("it should fallback to the default theme (macchiato)") {
                    base shouldBe Color.decode("#24273a")
                    text shouldBe Color.decode("#cad3f5")
                }
            }

            When("listing available themes") {
                val themes = CastorTheme.AVAILABLE_THEMES

                Then("it should contain at least the default themes") {
                    themes.contains("macchiato") shouldBe true
                    themes.contains("frappe") shouldBe true
                    themes.contains("latte") shouldBe true
                    themes.contains("mocha") shouldBe true
                }
            }
        }
    })
