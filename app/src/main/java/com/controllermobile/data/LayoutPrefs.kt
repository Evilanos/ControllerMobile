package com.controllermobile.data

import android.content.Context

enum class ControllerLayout { XBOX, PLAYSTATION, SWITCH }

enum class TriggerMode { ANALOG, DIGITAL }

class LayoutPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var layout: ControllerLayout
        get() = enumOrNull<ControllerLayout>(prefs.getString(KEY_LAYOUT, null)) ?: ControllerLayout.XBOX
        set(value) = prefs.edit().putString(KEY_LAYOUT, value.name).apply()

    var triggerMode: TriggerMode
        get() = enumOrNull<TriggerMode>(prefs.getString(KEY_TRIGGER, null)) ?: TriggerMode.ANALOG
        set(value) = prefs.edit().putString(KEY_TRIGGER, value.name).apply()

    var appearance: Appearance
        get() = appearanceFromJson(prefs.getString(KEY_APPEARANCE, null))
        set(value) = prefs.edit().putString(KEY_APPEARANCE, value.toJson()).apply()

    /** Posisi tombol disimpan terpisah untuk tiap layout. */
    fun placements(layout: ControllerLayout): Placements =
        placementsFromJson(prefs.getString(placementsKey(layout), null), defaultPlacements(layout))

    fun savePlacements(layout: ControllerLayout, placements: Placements) =
        prefs.edit().putString(placementsKey(layout), placements.toJson()).apply()

    private fun placementsKey(layout: ControllerLayout) = "placements_${layout.name}"

    private companion object {
        const val KEY_LAYOUT = "layout"
        const val KEY_TRIGGER = "trigger_mode"
        const val KEY_APPEARANCE = "appearance"
    }
}

private inline fun <reified T : Enum<T>> enumOrNull(name: String?): T? =
    enumValues<T>().firstOrNull { it.name == name }
