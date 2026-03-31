package com.urang.castor.ui

import com.intellij.openapi.project.Project
import com.urang.castor.service.CastorService
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.every
import io.mockk.mockk

class CastorStatusBarWidgetFactorySpec :
    BehaviorSpec({
        isolationMode = IsolationMode.InstancePerLeaf

        val project = mockk<Project>(relaxed = true)
        val service = mockk<CastorService>(relaxed = true)
        val factory = CastorStatusBarWidgetFactory()

        // Ensure CastorService.getInstance(project) returns our mock service
        every { project.getService(CastorService::class.java) } returns service

        Given("a CastorStatusBarWidgetFactory") {
            When("checking the widget ID") {
                Then("it should match the widget's ID") {
                    factory.getId() shouldBe "CastorStatusWidget"
                }
            }

            When("checking if available for project") {
                Then("it should always be available (default)") {
                    factory.isAvailable(project) shouldBe true
                }
            }

            When("creating a widget") {
                val widget = factory.createWidget(project)

                Then("it should create a non-null CastorStatusBarWidget") {
                    widget.shouldNotBe(null)
                    widget.ID() shouldBe "CastorStatusWidget"
                }
            }
        }
    })
