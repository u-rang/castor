package com.urang.castor.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.StatusBar
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.urang.castor.CastorBundle

class CastorStatusBarWidgetFactory : StatusBarWidgetFactory {
    override fun getId(): String = "CastorStatusWidget"

    override fun getDisplayName(): String = CastorBundle.message("status.bar.display.name")

    override fun isAvailable(project: Project): Boolean = true

    override fun createWidget(project: Project): StatusBarWidget = CastorStatusBarWidget(project)

    override fun disposeWidget(widget: StatusBarWidget) {
        // Handle disposal if needed
    }

    override fun canBeEnabledOn(statusBar: StatusBar): Boolean = true
}
