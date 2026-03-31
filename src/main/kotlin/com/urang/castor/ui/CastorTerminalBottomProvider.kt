package com.urang.castor.ui

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.urang.castor.service.CastorService
import javax.swing.JComponent

class CastorTerminalBottomProvider {
    fun getComponent(
        editor: Editor,
        project: Project,
    ): JComponent? {
        // Only provide the status line for Gemini-related terminal editors
        val documentText = editor.document.text
        if (documentText.contains("Gemini") || documentText.contains("Castor")) {
            val statusLine = CastorStatusLine(project)
            CastorService.getInstance(project).registerStatusLine(statusLine, editor)
            return statusLine
        }
        return null
    }
}
