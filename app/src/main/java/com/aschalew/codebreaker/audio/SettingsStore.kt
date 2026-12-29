package com.aschalew.codebreaker.audio

import android.content.Context

/** Persists the mute preference (not sensitive data). */
interface SettingsStore {
    var muted: Boolean
}

class PrefsSettingsStore(context: Context) : SettingsStore {
    private val prefs = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)
    override var muted: Boolean
        get() = prefs.getBoolean(KEY_MUTED, false)
        set(value) = prefs.edit().putBoolean(KEY_MUTED, value).apply()

    private companion object {
        const val KEY_MUTED = "muted"
    }
}
