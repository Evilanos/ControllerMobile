package com.controllermobile

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.controllermobile.data.Appearance
import com.controllermobile.data.BackgroundType
import com.controllermobile.data.TriggerMode
import com.controllermobile.data.defaultPlacements
import com.controllermobile.ui.AppearanceScreen
import com.controllermobile.ui.ControllerScreen
import com.controllermobile.ui.HomeScreen
import com.controllermobile.ui.LayoutEditorScreen
import com.controllermobile.ui.style
import com.controllermobile.ui.theme.ControllerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ControllerApp
        setContent {
            ControllerTheme {
                AppRoot(app)
            }
        }
    }
    // Gamepad sengaja tidak dimatikan di onDestroy: GamepadService yang
    // menjaganya tetap aktif sampai pengguna menekan "Matikan".
}

private enum class Screen { HOME, CONTROLLER, EDITOR, APPEARANCE }

/** Izin wajib agar gamepad bisa jalan. */
private fun requiredPermissions(): List<String> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        listOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE)
    } else {
        emptyList()
    }

/** Izin opsional: notifikasi status di background. */
private fun optionalPermissions(): List<String> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        listOf(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        emptyList()
    }

private fun hasPermissions(context: Context, permissions: List<String>) = permissions.all {
    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
}

@Composable
private fun AppRoot(app: ControllerApp) {
    val manager = app.gamepad
    val prefs = app.prefs
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val required = remember { requiredPermissions() }
    val toRequest = remember { (required + optionalPermissions()).toTypedArray() }
    var granted by remember { mutableStateOf(hasPermissions(context, required)) }
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var layout by remember { mutableStateOf(prefs.layout) }
    var triggerMode by remember { mutableStateOf(prefs.triggerMode) }
    var placements by remember(layout) { mutableStateOf(prefs.placements(layout)) }
    var appearance by remember { mutableStateOf(prefs.appearance) }

    fun updateAppearance(value: Appearance) {
        appearance = value
        prefs.appearance = value
    }

    // Gambar wallpaper dimuat ulang tiap kali gambarnya diganti
    val wallpaper: ImageBitmap? by produceState<ImageBitmap?>(
        initialValue = null,
        appearance.background,
        appearance.wallpaperVersion,
    ) {
        value = if (appearance.background == BackgroundType.IMAGE) {
            app.wallpaper.load()?.asImageBitmap()
        } else {
            null
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            if (app.wallpaper.import(uri)) {
                updateAppearance(
                    appearance.copy(
                        background = BackgroundType.IMAGE,
                        wallpaperVersion = System.currentTimeMillis(),
                    )
                )
            } else {
                Toast.makeText(context, "Gambar tidak bisa dibuka", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted = hasPermissions(context, required) }

    LaunchedEffect(Unit) {
        if (!hasPermissions(context, toRequest.toList())) permissionLauncher.launch(toRequest)
    }
    LaunchedEffect(granted) {
        if (granted) GamepadService.start(context)
    }

    when (screen) {
        Screen.HOME -> HomeScreen(
            manager = manager,
            layout = layout,
            onLayoutChange = {
                layout = it
                prefs.layout = it
            },
            triggerMode = triggerMode,
            onTriggerModeChange = {
                triggerMode = it
                prefs.triggerMode = it
            },
            permissionsGranted = granted,
            onRequestPermissions = { permissionLauncher.launch(toRequest) },
            onStartGamepad = { GamepadService.start(context) },
            onStopGamepad = { GamepadService.stop(context) },
            onEditLayout = { screen = Screen.EDITOR },
            onEditAppearance = { screen = Screen.APPEARANCE },
            onPlay = { screen = Screen.CONTROLLER },
        )

        Screen.CONTROLLER -> {
            val exit = {
                manager.resetInputs()
                screen = Screen.HOME
            }
            BackHandler(onBack = exit)
            FullscreenKeepAwake()
            ControllerScreen(
                manager = manager,
                style = layout.style(),
                placements = placements,
                appearance = appearance,
                wallpaper = wallpaper,
                analogTriggers = triggerMode == TriggerMode.ANALOG,
                onExit = exit,
            )
        }

        Screen.EDITOR -> {
            BackHandler { screen = Screen.HOME }
            FullscreenKeepAwake()
            LayoutEditorScreen(
                style = layout.style(),
                initial = placements,
                defaults = defaultPlacements(layout),
                appearance = appearance,
                wallpaper = wallpaper,
                analogTriggers = triggerMode == TriggerMode.ANALOG,
                onSave = {
                    prefs.savePlacements(layout, it)
                    placements = it
                    screen = Screen.HOME
                },
                onCancel = { screen = Screen.HOME },
            )
        }

        Screen.APPEARANCE -> {
            BackHandler { screen = Screen.HOME }
            AppearanceScreen(
                style = layout.style(),
                placements = placements,
                appearance = appearance,
                wallpaper = wallpaper,
                analogTriggers = triggerMode == TriggerMode.ANALOG,
                onChange = { updateAppearance(it) },
                onPickImage = {
                    imagePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onRemoveImage = {
                    app.wallpaper.delete()
                    updateAppearance(appearance.copy(background = BackgroundType.LAYOUT))
                },
                onBack = { screen = Screen.HOME },
            )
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
