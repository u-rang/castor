package com.urang.castor.settings

class CastorSettingsFixture {
    companion object {
        fun create(): CastorSettingsState {
            val state = CastorSettingsState()
            state.geminiExecutablePath = "gemini-cli-test"
            state.shellOptions = "--verbose"
            state.selectedTheme = "mocha"
            return state
        }
    }
}
