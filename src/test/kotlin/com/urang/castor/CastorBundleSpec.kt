package com.urang.castor

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldNotBe

class CastorBundleSpec :
    BehaviorSpec({

        Given("the Castor resource bundle") {
            When("getting a known message key") {
                val message = CastorBundle.message("setting.general.group.title")

                Then("it should return the correct localized string") {
                    message shouldNotBe "setting.general.group.title"
                    message shouldNotBe "!setting.general.group.title!"
                }
            }

            When("getting another known message key") {
                val message = CastorBundle.message("notification.group.castor")

                Then("it should return the non-empty string") {
                    message shouldNotBe ""
                }
            }
        }
    })
