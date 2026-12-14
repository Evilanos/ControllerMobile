package com.controllermobile

import android.app.Application
import com.controllermobile.bluetooth.HidGamepadManager
import com.controllermobile.data.LayoutPrefs

class ControllerApp : Application() {
    lateinit var gamepad: HidGamepadManager
        private set
    lateinit var prefs: LayoutPrefs
        private set

    override fun onCreate() {
        super.onCreate()
        gamepad = HidGamepadManager(this)
        prefs = LayoutPrefs(this)
    }
}
