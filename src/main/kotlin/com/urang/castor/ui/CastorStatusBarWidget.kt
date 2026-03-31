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
        JLabel("Gemini: Loading...").apply {
            font = UIUtil.getLabelFont(UIUtil.FontSize.SMALL)
        }

    private val panel =
        JPanel().apply {
            isOpaque = false
            layout = java.awt.BorderLayout()
            add(label, java.awt.BorderLayout.CENTER)
            border = JBUI.Borders.empty(0, 5)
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
        contextFiles: Int,
    ) {
        label.text = "Gemini: $model | $tokens tokens | $contextFiles files"
        label.repaint()
    }
}
