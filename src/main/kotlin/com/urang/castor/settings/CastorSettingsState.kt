package com.urang.castor.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.xmlb.XmlSerializerUtil
import com.urang.castor.common.CastorConfig

@Service(Service.Level.APP)
@State(
    name = "com.urang.castor.settings.CastorSettingsState",
    storages = [Storage("CastorSettings.xml")],
)
class CastorSettingsState : PersistentStateComponent<CastorSettingsState> {
    var geminiExecutablePath: String = CastorConfig.DEFAULT_CLI_COMMAND
    var shellOptions: String = ""
    var selectedTheme: String = CastorConfig.DEFAULT_THEME

    override fun getState(): CastorSettingsState = this

    override fun loadState(state: CastorSettingsState) {
        XmlSerializerUtil.copyBean(state, this)
    }

    companion object {
        val instance: CastorSettingsState
            get() = ApplicationManager.getApplication().getService(CastorSettingsState::class.java)
    }
}
