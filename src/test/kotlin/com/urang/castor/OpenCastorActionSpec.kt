package com.urang.castor

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.Project
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class OpenCastorActionSpec :
    BehaviorSpec({
        isolationMode = IsolationMode.InstancePerLeaf

        val project = mockk<Project>(relaxed = true)
        val event = mockk<AnActionEvent>(relaxed = true)
        val action = OpenCastorAction()

        Given("OpenCastorAction") {
            every { event.project } returns project

            When("updating the action") {
                action.update(event)

                Then("it should not crash and potentially enable the action if project is present") {
                    // Action should be enabled if project exists
                }
            }

            When("performing the action (actionPerformed)") {
                Then("it should not crash when project is null") {
                    every { event.project } returns null
                    action.actionPerformed(event)
                }

                // Testing with valid project might involve heavier mocking of TerminalManager,
                // so we focus on ensuring safe execution for now.
            }
        }
    })
