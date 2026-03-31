package com.urang.castor.settings

import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import com.intellij.util.ui.JBUI
import com.urang.castor.CastorBundle
import com.urang.castor.service.CastorService
import javax.swing.JPanel

class CastorConfigurable(
    private val project: Project,
) : Configurable {
    private val logger = Logger.getInstance(CastorConfigurable::class.java)
    private var settingsPanel: JPanel? = null
    private val geminiExecutableField = JBTextField()
    private val shellOptionsField = JBTextField()

    override fun getDisplayName(): String = "Castor (Gemini CLI)"

    override fun createComponent(): JPanel? {
        settingsPanel =
            FormBuilder
                .createFormBuilder()
                .addLabeledComponent(JBLabel(CastorBundle.message("setting.gemini.cli.path.label")), geminiExecutableField, 1, false)
                .addLabeledComponent(JBLabel(CastorBundle.message("setting.command.options.label")), shellOptionsField, 1, false)
                .addComponentFillVertically(JPanel(), 0)
                .panel

        return settingsPanel
    }

    override fun isModified(): Boolean {
        val settings = CastorSettingsState.instance
        return geminiExecutableField.text != settings.geminiExecutablePath ||
            shellOptionsField.text != settings.shellOptions
    }

    override fun apply() {
        val settings = CastorSettingsState.instance
        settings.geminiExecutablePath = geminiExecutableField.text
        settings.shellOptions = shellOptionsField.text
    }

    override fun reset() {
        val settings = CastorSettingsState.instance
        geminiExecutableField.text = settings.geminiExecutablePath
        shellOptionsField.text = settings.shellOptions
    }

    override fun disposeUIResources() {
        settingsPanel = null
    }
}
