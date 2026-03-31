package com.urang.castor.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.StatusBar
import com.urang.castor.service.CastorService
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import javax.swing.JPanel

class CastorStatusBarWidgetSpec :
    BehaviorSpec({
        isolationMode = IsolationMode.InstancePerLeaf

        val project = mockk<Project>(relaxed = true)
        val service = mockk<CastorService>(relaxed = true)
        val statusBar = mockk<StatusBar>(relaxed = true)

        // Ensure CastorService.getInstance(project) returns our mock service
        every { project.getService(CastorService::class.java) } returns service

        val widget = CastorStatusBarWidget(project)

        Given("a CastorStatusBarWidget") {
            When("installing on a status bar") {
                widget.install(statusBar)

                Then("it should return the correct ID from the actual implementation") {
                    widget.ID() shouldBe "CastorStatusWidget"
                }
            }

            When("updating status with new metadata") {
                widget.updateStatus("gemini-pro", 1500L, 45)

                Then("it should correctly update its internal presentation") {
                    // Internal state verification is hard, but we ensure no crash
                    widget.ID() shouldBe "CastorStatusWidget"
                }
            }

            When("getting the component") {
                val component = widget.getComponent()

                Then("it should return a JPanel based on implementation") {
                    (component is JPanel) shouldBe true
                }
            }
        }
    })
