package com.urang.castor.ui

import com.intellij.ide.ui.UISettings
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.project.Project
import com.intellij.ui.JBColor
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.Font
import javax.swing.JLabel
import javax.swing.JPanel

class CastorStatusLine(
    private val project: Project,
) : JPanel() {
    private val modelLabel = createLabel("Model: -", true)
    private val tokenLabel = createLabel("0 tokens", false)
    private val contextLabel = createLabel("0%", false)
    private val statusLabel =
        createLabel("● Ready", false).apply {
            foreground = JBColor(0x94E2D5, 0x94E2D5) // Catppuccin Teal
        }

    init {
        layout = BorderLayout()
        isOpaque = true
        updateTheme()

        val leftPanel =
            JPanel(FlowLayout(FlowLayout.LEFT, JBUI.scale(15), JBUI.scale(2))).apply {
                isOpaque = false
                add(statusLabel)
                add(modelLabel)
            }

        val rightPanel =
            JPanel(FlowLayout(FlowLayout.RIGHT, JBUI.scale(15), JBUI.scale(2))).apply {
                isOpaque = false
                add(tokenLabel)
                add(contextLabel)
            }

        add(leftPanel, BorderLayout.WEST)
        add(rightPanel, BorderLayout.EAST)

        preferredSize = Dimension(-1, JBUI.scale(22))
        border = JBUI.Borders.customLine(JBColor(0x313244, 0x313244), 1, 0, 0, 0)
    }

    private fun createLabel(
        text: String,
        bold: Boolean,
    ): JLabel {
        val fontSize = UISettings.getInstance().fontSize.toFloat()
        return JLabel(text).apply {
            font = UIUtil.getLabelFont().deriveFont(if (bold) Font.BOLD else Font.PLAIN, fontSize)
            foreground = JBColor.namedColor("Label.foreground", JBColor(0xCDD6F4, 0xCDD6F4))
        }
    }

    fun updateTheme() {
        val scheme = EditorColorsManager.getInstance().globalScheme
        background = scheme.defaultBackground

        val labels = listOf(modelLabel, tokenLabel, contextLabel, statusLabel)
        val fontSize = UISettings.getInstance().fontSize.toFloat()
        labels.forEach {
            it.font = it.font.deriveFont(fontSize)
            if (it != statusLabel) {
                it.foreground = scheme.defaultForeground
            }
        }
        revalidate()
        repaint()
    }

    fun updateMetadata(
        model: String,
        tokens: Long,
        filesOrPercent: Int,
        status: String = "Active",
    ) {
        UIUtil.invokeLaterIfNeeded {
            modelLabel.text = "Model: $model"
            tokenLabel.text = "${formatTokens(tokens)} tokens"
            contextLabel.text = if (filesOrPercent > 100) "$filesOrPercent files" else "$filesOrPercent% ctx"
            statusLabel.text = "● $status"

            // Status-based color
            statusLabel.foreground =
                when {
                    status.contains("Thinking", ignoreCase = true) -> JBColor(0xF5E0DC, 0xF5E0DC)

                    // Rosewater
                    status.contains("Processing", ignoreCase = true) -> JBColor(0x89B4FA, 0x89B4FA)

                    // Blue
                    else -> JBColor(0xA6E3A1, 0xA6E3A1) // Green
                }
            repaint()
        }
    }

    private fun formatTokens(tokens: Long): String = if (tokens >= 1000) "${String.format("%.1f", tokens / 1000.0)}k" else tokens.toString()
}
