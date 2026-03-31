package com.urang.castor.ui

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import javax.swing.JComponent

/**
 * In 2025.3, we need to adapt to the new terminal engine.
 */
class CastorTerminalBottomProvider {
    // This provider is currently inactive in 2025.3.
    fun getComponent(
        editor: Editor,
        project: Project,
    ): JComponent? = null
}
