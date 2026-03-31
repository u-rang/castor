package com.urang.castor.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.CustomStatusBarWidget
import com.intellij.openapi.wm.StatusBar
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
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
        }

    override fun ID(): String = "CastorStatusWidget"

    // Modern IntelliJ versions (2024.x+) deprecate getPresentation() in favor of specific types.
    // CustomStatusBarWidget uses getComponent() instead.
    // We do NOT override getPresentation() to avoid binary compatibility issues reported by the IDE.

    override fun install(statusBar: StatusBar) {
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
