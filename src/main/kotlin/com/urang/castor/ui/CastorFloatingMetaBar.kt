package com.urang.castor.ui

import com.intellij.openapi.project.Project
import com.intellij.ui.JBColor
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import javax.swing.JLabel
import javax.swing.JPanel

class CastorFloatingMetaBar(
    private val project: Project,
) : JPanel() {
    private val modelLabel =
        JLabel("Model: -").apply {
            foreground = JBColor.namedColor("Label.foreground", JBColor(0xCDD6F4, 0xCDD6F4))
            font = UIUtil.getLabelFont(UIUtil.FontSize.SMALL)
        }

    private val statsLabel =
        JLabel("0 tokens | 0 files").apply {
            foreground = JBColor.namedColor("Label.infoForeground", JBColor(0xBAC2DE, 0xBAC2DE))
            font = UIUtil.getLabelFont(UIUtil.FontSize.SMALL)
        }

    init {
        isOpaque = false
        layout = BorderLayout()

        val contentPanel =
            JPanel().apply {
                isOpaque = false
                layout = BorderLayout(JBUI.scale(10), 0)
                add(modelLabel, BorderLayout.WEST)
                add(statsLabel, BorderLayout.CENTER)
                border = JBUI.Borders.empty(4, 12)
            }

        add(contentPanel, BorderLayout.CENTER)
        // Set a fixed preferred size for the popup
        preferredSize = Dimension(JBUI.scale(240), JBUI.scale(28))
    }

    override fun paintComponent(g: Graphics) {
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)

        // Semi-transparent dark background (Catppuccin style)
        val bgColor = JBColor(0x11111B, 0x11111B)
        g2.color = java.awt.Color(bgColor.red, bgColor.green, bgColor.blue, 220)

        g2.fillRoundRect(0, 0, width, height, 12, 12)

        // Subtle border
        g2.color = JBColor(0x313244, 0x313244)
        g2.drawRoundRect(0, 0, width - 1, height - 1, 12, 12)

        g2.dispose()
    }

    fun updateMetadata(
        model: String,
        tokens: Long,
        files: Int,
    ) {
        UIUtil.invokeLaterIfNeeded {
            modelLabel.text = "Model: $model"
            statsLabel.text = "${formatTokens(tokens)} tokens | $files files"
            revalidate()
            repaint()
        }
    }

    private fun formatTokens(tokens: Long): String = if (tokens >= 1000) "${String.format("%.1f", tokens / 1000.0)}k" else tokens.toString()
}
