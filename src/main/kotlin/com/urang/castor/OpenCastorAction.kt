package com.urang.castor

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.diagnostic.Logger
import com.urang.castor.common.CastorConstants
import com.urang.castor.service.CastorService

class OpenCastorAction : AnAction() {
    private val logger = Logger.getInstance(OpenCastorAction::class.java)

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val project = e.project
        e.presentation.isEnabledAndVisible = project != null
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        try {
            CastorService.getInstance(project).openCastorTerminal()
        } catch (err: Exception) {
            logger.warn("Failed to open Castor CLI", err)

            NotificationGroupManager
                .getInstance()
                .getNotificationGroup(CastorConstants.NOTIFICATION_GROUP_ID)
                .createNotification(
                    "Castor error",
                    "Failed to open Castor: ${err.message}",
                    NotificationType.ERROR,
                ).notify(project)
        }
    }
}
