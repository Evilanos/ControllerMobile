package com.controllermobile

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.controllermobile.bluetooth.HidGamepadManager
import com.controllermobile.data.LayoutPrefs
import com.controllermobile.ui.ControllerScreen
import com.controllermobile.ui.HomeScreen
import com.controllermobile.ui.style
import com.controllermobile.ui.theme.ControllerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ControllerApp
        setContent {
            ControllerTheme {
                AppRoot(app.gamepad, app.prefs)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) (application as ControllerApp).gamepad.stop()
    }
}

private enum class Screen { HOME, CONTROLLER }

private fun requiredPermissions(): Array<String> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE)
    } else {
        emptyArray()
    }

private fun hasPermissions(context: Context, permissions: Array<String>) = permissions.all {
    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
}

@Composable
private fun AppRoot(manager: HidGamepadManager, prefs: LayoutPrefs) {
    val context = LocalContext.current
    val permissions = remember { requiredPermissions() }
    var granted by remember { mutableStateOf(hasPermissions(context, permissions)) }
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var layout by remember { mutableStateOf(prefs.layout) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result -> granted = result.values.all { it } }

    LaunchedEffect(Unit) {
        if (!granted) permissionLauncher.launch(permissions)
    }
    LaunchedEffect(granted) {
        if (granted) manager.start()
    }

    when (screen) {
        Screen.HOME -> HomeScreen(
            manager = manager,
            layout = layout,
            onLayoutChange = {
                layout = it
                prefs.layout = it
            },
            permissionsGranted = granted,
            onRequestPermissions = { permissionLauncher.launch(permissions) },
            onPlay = { screen = Screen.CONTROLLER },
        )

        Screen.CONTROLLER -> {
            val exit = {
                manager.resetInputs()
                screen = Screen.HOME
            }
            BackHandler(onBack = exit)
            FullscreenKeepAwake()
            ControllerScreen(manager = manager, style = layout.style(), onExit = exit)
        }
    }
}

/** Layar penuh (sembunyikan status/nav bar) dan cegah layar mati saat bermain. */
@Composable
private fun FullscreenKeepAwake() {
    val context = LocalContext.current
    val view = LocalView.current
    DisposableEffect(Unit) {
        val window = context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
