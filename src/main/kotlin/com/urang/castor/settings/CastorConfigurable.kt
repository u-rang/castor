package com.urang.castor.settings

import com.intellij.icons.AllIcons
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.EditorColors
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.editor.colors.EditorColorsScheme
import com.intellij.openapi.editor.event.DocumentEvent
import com.intellij.openapi.editor.event.DocumentListener
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.TextBrowseFolderListener
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.EditorTextField
import com.intellij.ui.JBColor
import com.intellij.ui.TitledSeparator
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import com.intellij.util.ui.JBUI
import com.urang.castor.CastorBundle
import com.urang.castor.common.CastorConfig
import com.urang.castor.service.CastorService
import com.urang.castor.ui.CastorTheme
import java.io.IOException
import javax.swing.JPanel

class CastorConfigurable(
    private val project: Project,
) : Configurable {
    private val logger = Logger.getInstance(CastorConfigurable::class.java)
    private var settingsPanel: JPanel? = null
    private val geminiExecutableField = TextFieldWithBrowseButton()
    private val shellOptionsField = JBTextField()
    private val themeComboBox = ComboBox(CastorTheme.AVAILABLE_THEMES.toTypedArray())
    private lateinit var geminiMdEditor: EditorTextField
    private val warningLabel =
        JBLabel().apply {
            // Initialize with warning state
        }

    override fun getDisplayName(): String = "Castor (Gemini CLI)"

    override fun createComponent(): JPanel? {
        val descriptor = FileChooserDescriptorFactory.createSingleFileNoJarsDescriptor()
        descriptor.title = "Select Gemini Executable"
        descriptor.description = "Choose the gemini cli executable file"
        geminiExecutableField.addBrowseFolderListener(TextBrowseFolderListener(descriptor))

        val fileType = FileTypeManager.getInstance().getFileTypeByExtension("md")
        geminiMdEditor = EditorTextField(CastorService.getInstance(project).loadGeminiMd(), project, fileType)
        geminiMdEditor.setOneLineMode(false)
        geminiMdEditor.ensureWillComputePreferredSize()

        geminiMdEditor.addSettingsProvider { editor ->
            editor.settings.isUseSoftWraps = true
            editor.contentComponent.isFocusable = true
            val theme = themeComboBox.item ?: CastorConfig.DEFAULT_THEME
            updateEditorTheme(editor as EditorEx, theme)
        }

        themeComboBox.addActionListener {
            val editor = geminiMdEditor.editor as? EditorEx
            if (editor != null) {
                updateEditorTheme(editor, themeComboBox.item as String)
            }
        }

        geminiMdEditor.addDocumentListener(
            object : DocumentListener {
                override fun documentChanged(event: DocumentEvent) {
                    updateWarning()
                }
            },
        )

        settingsPanel =
            FormBuilder
                .createFormBuilder()
                .addComponent(TitledSeparator(CastorBundle.message("setting.general.group.title")))
                .addLabeledComponent(JBLabel(CastorBundle.message("setting.gemini.cli.path.label")), geminiExecutableField, 1, false)
                .addComponentToRightColumn(
                    JBLabel(CastorBundle.message("setting.gemini.cli.path.comment")).apply {
                        foreground = JBColor.GRAY
                        font = JBUI.Fonts.smallFont()
                        border = JBUI.Borders.emptyBottom(5)
                    },
                ).addLabeledComponent(JBLabel(CastorBundle.message("setting.command.options.label")), shellOptionsField, 1, false)
                .addComponentToRightColumn(
                    JBLabel(CastorBundle.message("setting.command.options.comment")).apply {
                        foreground = JBColor.GRAY
                        font = JBUI.Fonts.smallFont()
                    },
                ).addComponent(JPanel().apply { border = JBUI.Borders.empty(10, 0) }) // Spacer
                .addComponent(TitledSeparator(CastorBundle.message("setting.project.context.group.title")))
                .addLabeledComponent(JBLabel(CastorBundle.message("setting.theme.label")), themeComboBox, 1, false)
                .addComponent(JBLabel(CastorBundle.message("setting.gemini.md.preview.label")))
                .addComponent(warningLabel)
                .addComponentFillVertically(geminiMdEditor, 10)
                .panel

        return settingsPanel
    }

    private fun updateEditorTheme(
        editor: EditorEx,
        themeName: String,
    ) {
        val (base, text) = CastorTheme.getThemeColors(themeName)

        geminiMdEditor.background = base
        editor.backgroundColor = base
        editor.component.background = base
        editor.contentComponent.background = base

        val globalScheme =
            EditorColorsManager
                .getInstance()
                .globalScheme
        val scheme = globalScheme.clone() as EditorColorsScheme

        scheme.setColor(EditorColors.CARET_ROW_COLOR, base)
        scheme.setColor(EditorColors.GUTTER_BACKGROUND, base)

        val attributes =
            scheme.getAttributes(HighlighterColors.TEXT)
                ?: TextAttributes()

        val newAttributes = attributes.clone()
        newAttributes.foregroundColor = text
        newAttributes.backgroundColor = base

        scheme.setAttributes(HighlighterColors.TEXT, newAttributes)

        editor.colorsScheme = scheme
        editor.contentComponent.repaint()
    }

    override fun isModified(): Boolean {
        val settings = CastorSettingsState.instance
        if (geminiExecutableField.text != settings.geminiExecutablePath) return true
        if (shellOptionsField.text != settings.shellOptions) return true
        if (themeComboBox.item != settings.selectedTheme) return true

        val fileContent = CastorService.getInstance(project).loadGeminiMd()
        return geminiMdEditor.text != fileContent
    }

    override fun apply() {
        val settings = CastorSettingsState.instance
        settings.geminiExecutablePath = geminiExecutableField.text
        settings.shellOptions = shellOptionsField.text
        settings.selectedTheme = themeComboBox.item as String

        try {
            CastorService.getInstance(project).saveGeminiMd(geminiMdEditor.text)
        } catch (e: IOException) {
            logger.warn("Failed to save ${CastorConfig.DEFAULT_CONTEXT_FILE} during settings apply", e)
        }
    }

    override fun reset() {
        val settings = CastorSettingsState.instance
        geminiExecutableField.text = settings.geminiExecutablePath
        shellOptionsField.text = settings.shellOptions
        themeComboBox.item = settings.selectedTheme

        val content = CastorService.getInstance(project).loadGeminiMd()
        geminiMdEditor.text = content

        updateWarning()
    }

    override fun disposeUIResources() {
        settingsPanel = null
    }

    private fun updateWarning() {
        val content = geminiMdEditor.text
        val showWarning = content.isBlank()

        if (showWarning) {
            warningLabel.icon = AllIcons.General.Warning
            warningLabel.text = CastorBundle.message("setting.warning.missing.or.empty")
            warningLabel.foreground = JBColor.RED
        } else {
            warningLabel.icon = null
            warningLabel.text = " "
            warningLabel.foreground = JBColor.background()
        }
    }
}
