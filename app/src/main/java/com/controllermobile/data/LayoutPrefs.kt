package com.controllermobile.data

import android.content.Context

enum class ControllerLayout { XBOX, PLAYSTATION }

class LayoutPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var layout: ControllerLayout
        get() = prefs.getString(KEY_LAYOUT, null)
            ?.let { name -> ControllerLayout.entries.firstOrNull { it.name == name } }
            ?: ControllerLayout.XBOX
        set(value) = prefs.edit().putString(KEY_LAYOUT, value.name).apply()

    private companion object {
        const val KEY_LAYOUT = "layout"
    }
}
