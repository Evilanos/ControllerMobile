package com.controllermobile

import android.app.Application
import com.controllermobile.bluetooth.HidGamepadManager
import com.controllermobile.data.LayoutPrefs
import com.controllermobile.data.WallpaperStore

class ControllerApp : Application() {
    lateinit var gamepad: HidGamepadManager
        private set
    lateinit var prefs: LayoutPrefs
        private set
    lateinit var wallpaper: WallpaperStore
        private set

    override fun onCreate() {
        super.onCreate()
        gamepad = HidGamepadManager(this)
        prefs = LayoutPrefs(this)
        wallpaper = WallpaperStore(this)
    }
}
