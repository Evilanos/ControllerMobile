package com.controllermobile.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.controllermobile.bluetooth.GamepadButton
import com.controllermobile.bluetooth.HidGamepadManager
import com.controllermobile.bluetooth.HidStatus
import com.controllermobile.data.Appearance
import com.controllermobile.data.BackgroundType
import com.controllermobile.data.ControlId
import com.controllermobile.data.Placement
import com.controllermobile.data.Placements
import com.controllermobile.ui.components.DPadControl
import com.controllermobile.ui.components.DiamondLayout
import com.controllermobile.ui.components.FaceButton
import com.controllermobile.ui.components.Joystick
import com.controllermobile.ui.components.LabelButton
import com.controllermobile.ui.components.LocalAppearance
import com.controllermobile.ui.components.TriggerButton
import com.controllermobile.ui.components.round
import com.controllermobile.ui.components.shoulder
import com.controllermobile.ui.components.small
import com.controllermobile.ui.components.trigger
import com.controllermobile.ui.theme.TextSecondary
import kotlin.math.roundToInt

private val Neutral = Color(0xFFB8C0CC)

/** Ukuran kontrol pada skala 100%. */
fun ControlId.baseSize(): DpSize = when (this) {
    ControlId.LT, ControlId.RT -> DpSize(92.dp, 56.dp)
    ControlId.LB, ControlId.RB -> DpSize(84.dp, 40.dp)
    ControlId.LEFT_STICK, ControlId.RIGHT_STICK -> DpSize(128.dp, 128.dp)
    ControlId.DPAD -> DpSize(120.dp, 120.dp)
    ControlId.FACE -> DpSize(150.dp, 150.dp)
    ControlId.HOME -> DpSize(52.dp, 52.dp)
    ControlId.BACK, ControlId.START -> DpSize(72.dp, 32.dp)
    ControlId.L3, ControlId.R3 -> DpSize(52.dp, 30.dp)
}

fun ControlId.displayName(style: LayoutStyle): String = when (this) {
    ControlId.LT -> style.lt
    ControlId.LB -> style.lb
    ControlId.RB -> style.rb
    ControlId.RT -> style.rt
    ControlId.LEFT_STICK -> "Stik kiri"
    ControlId.RIGHT_STICK -> "Stik kanan"
    ControlId.DPAD -> "D-pad"
    ControlId.FACE -> "Tombol ${style.bottom.label} ${style.right.label} ${style.left.label} ${style.top.label}"
    ControlId.HOME -> style.home
    ControlId.BACK -> style.back
    ControlId.START -> style.start
    ControlId.L3 -> style.l3
    ControlId.R3 -> style.r3
}

@Composable
fun ControllerScreen(
    manager: HidGamepadManager,
    style: LayoutStyle,
    placements: Placements,
    appearance: Appearance,
    wallpaper: ImageBitmap?,
    analogTriggers: Boolean,
    onExit: () -> Unit,
) {
    val status by manager.status.collectAsStateWithLifecycle()
    ControllerCanvas(
        style = style,
        placements = placements,
        appearance = appearance,
        wallpaper = wallpaper,
        analogTriggers = analogTriggers,
        manager = manager,
    ) {
        StatusBar(status, onExit, Modifier.align(Alignment.TopCenter))
    }
}

/**
 * Controller lengkap (latar + semua kontrol). [manager] null berarti
 * tidak mengirim input, dipakai untuk pratinjau.
 */
@Composable
fun ControllerCanvas(
    style: LayoutStyle,
    placements: Placements,
    appearance: Appearance,
    wallpaper: ImageBitmap?,
    analogTriggers: Boolean,
    manager: HidGamepadManager?,
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    val themed = style.applying(appearance)
    ControllerSurface(themed, appearance, wallpaper) { areaW, areaH ->
        ControlId.entries.forEach { id ->
            val placement = placements.getValue(id)
            PlacedControl(placement, id.baseSize() * placement.scale, areaW, areaH) {
                ControlContent(id, placement.scale, themed, analogTriggers, manager)
            }
        }
        overlay()
    }
}

/**
 * Latar controller (warna layout, warna pilihan, atau gambar) dan penyedia
 * [LocalAppearance]. [content] menerima ukuran area dalam piksel.
 */
@Composable
fun ControllerSurface(
    style: LayoutStyle,
    appearance: Appearance,
    wallpaper: ImageBitmap?,
    content: @Composable BoxScope.(areaW: Float, areaH: Float) -> Unit,
) {
    val background = when (appearance.background) {
        BackgroundType.COLOR -> Color(appearance.backgroundColor)
        BackgroundType.LAYOUT, BackgroundType.IMAGE -> style.background
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(background)
    ) {
        if (appearance.background == BackgroundType.IMAGE && wallpaper != null) {
            Image(
                bitmap = wallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = appearance.dim))
            )
        }
        CompositionLocalProvider(LocalAppearance provides appearance) {
            Box(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(8.dp)
            ) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    content(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
                }
            }
        }
    }
}

/** Menaruh kontrol dengan titik tengah di posisi [placement]. */
@Composable
fun PlacedControl(
    placement: Placement,
    size: DpSize,
    areaW: Float,
    areaH: Float,
    overlay: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val wPx = with(density) { size.width.toPx() }
    val hPx = with(density) { size.height.toPx() }
    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    (placement.x * areaW - wPx / 2).roundToInt(),
                    (placement.y * areaH - hPx / 2).roundToInt(),
                )
            }
            .size(size),
        contentAlignment = Alignment.Center,
    ) {
        content()
        overlay?.invoke(this)
    }
}

/**
 * Isi tiap kontrol. [manager] null berarti input tidak dikirim (mode edit/pratinjau).
 */
@Composable
fun ControlContent(
    id: ControlId,
    scale: Float,
    style: LayoutStyle,
    analogTriggers: Boolean,
    manager: HidGamepadManager?,
) {
    val appearance = LocalAppearance.current
    val shape = appearance.shape
    val size = id.baseSize() * scale
    val button = { b: GamepadButton -> { pressed: Boolean -> manager?.setButton(b, pressed); Unit } }
    val small = (12 * scale).sp

    Box(Modifier.graphicsLayer { alpha = appearance.opacity }, contentAlignment = Alignment.Center) {
        when (id) {
            ControlId.LT, ControlId.RT -> {
                val left = id == ControlId.LT
                TriggerButton(
                    label = if (left) style.lt else style.rt,
                    color = style.accent,
                    analog = analogTriggers,
                    onValueChange = { manager?.setTrigger(left, it) },
                    size = size,
                    shape = shape.trigger(left),
                    fontSize = (13 * scale).sp,
                )
            }
            ControlId.LB -> LabelButton(style.lb, style.accent, button(GamepadButton.LB), size.width, size.height,
                shape = shape.shoulder(), fontSize = (13 * scale).sp)
            ControlId.RB -> LabelButton(style.rb, style.accent, button(GamepadButton.RB), size.width, size.height,
                shape = shape.shoulder(), fontSize = (13 * scale).sp)
            ControlId.LEFT_STICK -> Joystick(style.accent, { x, y -> manager?.setLeftStick(x, y) }, size = size.width)
            ControlId.RIGHT_STICK -> Joystick(style.accent, { x, y -> manager?.setRightStick(x, y) }, size = size.width)
            ControlId.DPAD -> DPadControl(Neutral, { manager?.setDpad(it) }, size = size.width)
            ControlId.FACE -> {
                val cell = size.width / 3
                val font = (22 * scale).sp
                DiamondLayout(
                    cell = cell,
                    top = { FaceButton(style.top, button(GamepadButton.Y), cell, font) },
                    right = { FaceButton(style.right, button(GamepadButton.B), cell, font) },
                    bottom = { FaceButton(style.bottom, button(GamepadButton.A), cell, font) },
                    left = { FaceButton(style.left, button(GamepadButton.X), cell, font) },
                )
            }
            ControlId.HOME -> LabelButton(style.home, style.accent, button(GamepadButton.HOME), size.width, size.height,
                shape = shape.round(), fontSize = small)
            ControlId.BACK -> LabelButton(style.back, Neutral, button(GamepadButton.BACK), size.width, size.height,
                shape = shape.small(), fontSize = small)
            ControlId.START -> LabelButton(style.start, Neutral, button(GamepadButton.START), size.width, size.height,
                shape = shape.small(), fontSize = small)
            ControlId.L3 -> LabelButton(style.l3, Neutral, button(GamepadButton.L3), size.width, size.height,
                shape = shape.small(), fontSize = (11 * scale).sp)
            ControlId.R3 -> LabelButton(style.r3, Neutral, button(GamepadButton.R3), size.width, size.height,
                shape = shape.small(), fontSize = (11 * scale).sp)
        }
    }
}

@Composable
private fun StatusBar(status: HidStatus, onExit: () -> Unit, modifier: Modifier = Modifier) {
    val (color, text) = status.describe()
    Row(
        modifier = modifier
            .widthIn(max = 280.dp)
            .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(
            text,
            color = TextSecondary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(start = 6.dp),
        )
        TextButton(onClick = onExit) { Text("Menu", fontSize = 12.sp) }
    }
}
