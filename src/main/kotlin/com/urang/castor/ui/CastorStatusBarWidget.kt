package com.urang.castor.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.CustomStatusBarWidget
import com.intellij.openapi.wm.StatusBar
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import java.awt.Component
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel

class CastorStatusBarWidget(
    private val project: Project,
) : CustomStatusBarWidget {
    private val label =
        JLabel("Castor: Gemini CLI").apply {
            font = UIUtil.getLabelFont(UIUtil.FontSize.SMALL)
        }

    private val panel =
        JPanel(java.awt.BorderLayout()).apply {
            isOpaque = false
            add(label, java.awt.BorderLayout.CENTER)
            border = JBUI.Borders.empty(0, 5)
            cursor = java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR)
        }

    init {
        setupMouseListener()
    }

    private fun setupMouseListener() {
        panel.addMouseListener(
            object : java.awt.event.MouseAdapter() {
                override fun mouseClicked(e: java.awt.event.MouseEvent) {
                    showPopupMenu(e)
                }
            },
        )
    }

    private fun showPopupMenu(e: java.awt.event.MouseEvent) {
        val service =
            com.urang.castor.service.CastorService
                .getInstance(project)
        val actionGroup =
            com.intellij.openapi.actionSystem.DefaultActionGroup().apply {
                add(
                    object : com.intellij.openapi.project.DumbAwareAction("Export Current Session") {
                        override fun actionPerformed(e: com.intellij.openapi.actionSystem.AnActionEvent) {
                            service.exportCurrentSession()
                        }
                    },
                )
                add(
                    object : com.intellij.openapi.project.DumbAwareAction("Open Castor Settings") {
                        override fun actionPerformed(e: com.intellij.openapi.actionSystem.AnActionEvent) {
                            service.openSettings()
                        }
                    },
                )
                addSeparator()
                add(
                    object : com.intellij.openapi.project.DumbAwareAction("Cancel Current Operation") {
                        override fun actionPerformed(e: com.intellij.openapi.actionSystem.AnActionEvent) {
                            service.cancelCurrentOperation()
                        }
                    },
                )
            }

        val popup =
            com.intellij.openapi.ui.popup.JBPopupFactory
                .getInstance()
                .createActionGroupPopup(
                    "Castor: Gemini CLI",
                    actionGroup,
                    com.intellij.openapi.actionSystem.DataContext { key ->
                        if (com.intellij.openapi.actionSystem.CommonDataKeys.PROJECT
                                .`is`(key)
                        ) {
                            project
                        } else {
                            null
                        }
                    },
                    com.intellij.openapi.ui.popup.JBPopupFactory.ActionSelectionAid.SPEEDSEARCH,
                    true,
                )

        popup.showInScreenCoordinates(panel, e.locationOnScreen)
    }

    override fun ID(): String = "CastorStatusWidget"

    override fun install(statusBar: StatusBar) {
        // Official Spec: Register this widget to CastorService so it can receive updates
        com.urang.castor.service.CastorService
            .getInstance(project)
            .registerStatusBarWidget(this)
    }

    override fun getComponent(): JComponent = panel

    override fun dispose() {
        // Resource cleanup
    }

    fun updateStatus(
        model: String,
        tokens: Long,
        context: Int,
    ) {
        val formattedTokens =
            if (tokens >= 1000) {
                String.format("%.1fk", tokens / 1000.0).replace(".0k", "k")
            } else {
                tokens.toString()
            }
        label.text = "$model | tkn $formattedTokens | ctx $context%"
        label.repaint()
    }
}
