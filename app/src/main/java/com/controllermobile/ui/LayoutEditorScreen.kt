package com.controllermobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.ImageBitmap
import com.controllermobile.data.Appearance
import com.controllermobile.data.ControlId
import com.controllermobile.data.MAX_SCALE
import com.controllermobile.data.MIN_SCALE
import com.controllermobile.data.Placement
import com.controllermobile.data.Placements
import kotlin.math.roundToInt

/**
 * Editor posisi tombol: geser untuk memindah, ketuk untuk memilih lalu
 * atur ukurannya dengan slider.
 */
@Composable
fun LayoutEditorScreen(
    style: LayoutStyle,
    initial: Placements,
    defaults: Placements,
    appearance: Appearance,
    wallpaper: ImageBitmap?,
    analogTriggers: Boolean,
    onSave: (Placements) -> Unit,
    onCancel: () -> Unit,
) {
    val themed = style.applying(appearance)
    var current by remember { mutableStateOf(initial) }
    var selected by remember { mutableStateOf<ControlId?>(null) }
    var panelAtTop by remember { mutableStateOf(true) }

    fun update(id: ControlId, transform: (Placement) -> Placement) {
        current = current + (id to transform(current.getValue(id)))
    }

    ControllerSurface(themed, appearance, wallpaper) { areaW, areaH ->
        ControlId.entries.forEach { id ->
            val placement = current.getValue(id)
            PlacedControl(
                placement = placement,
                size = id.baseSize() * placement.scale,
                areaW = areaW,
                areaH = areaH,
                overlay = {
                    EditHandle(
                        selected = selected == id,
                        onSelect = { selected = id },
                        onDrag = { delta ->
                            update(id) {
                                it.copy(
                                    x = (it.x + delta.x / areaW).coerceIn(0f, 1f),
                                    y = (it.y + delta.y / areaH).coerceIn(0f, 1f),
                                )
                            }
                        },
                    )
                },
            ) {
                ControlContent(id, placement.scale, themed, analogTriggers, manager = null)
            }
        }

        // Panel kontrol editor (bisa dipindah atas/bawah agar tidak menutupi tombol)
        Column(
            modifier = Modifier
                .align(if (panelAtTop) Alignment.TopCenter else Alignment.BottomCenter)
                .width(340.dp)
                .background(Color(0xF0171B22), RoundedCornerShape(14.dp))
                .pointerInput(Unit) { detectTapGestures { } } // jangan teruskan sentuhan ke tombol di bawah
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            val sel = selected
            Text(
                if (sel == null) {
                    "Geser tombol untuk memindahkan. Ketuk tombol untuk mengubah ukuran."
                } else {
                    "${sel.displayName(style)} · ukuran ${(current.getValue(sel).scale * 100).roundToInt()}%"
                },
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp),
            )
            if (sel != null) {
                Slider(
                    value = current.getValue(sel).scale,
                    onValueChange = { v -> update(sel) { it.copy(scale = v) } },
                    valueRange = MIN_SCALE..MAX_SCALE,
                    colors = SliderDefaults.colors(thumbColor = themed.accent, activeTrackColor = themed.accent),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { panelAtTop = !panelAtTop }) {
                    Text(if (panelAtTop) "Panel ↓" else "Panel ↑", fontSize = 12.sp)
                }
                TextButton(onClick = {
                    current = defaults
                    selected = null
                }) { Text("Reset", fontSize = 12.sp) }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onCancel) { Text("Batal", fontSize = 12.sp) }
                Button(onClick = { onSave(current) }) { Text("Simpan", fontSize = 12.sp) }
            }
        }
    }
}

/** Lapisan di atas kontrol saat mode edit: menangkap tap & drag. */
@Composable
private fun BoxScope.EditHandle(
    selected: Boolean,
    onSelect: () -> Unit,
    onDrag: (Offset) -> Unit,
) {
    val select by rememberUpdatedState(onSelect)
    val drag by rememberUpdatedState(onDrag)
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier
            .matchParentSize()
            .background(Color.White.copy(alpha = if (selected) 0.12f else 0f), shape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = Color.White.copy(alpha = if (selected) 0.9f else 0.3f),
                shape = shape,
            )
            .pointerInput(Unit) { detectTapGestures { select() } }
            .pointerInput(Unit) {
                detectDragGestures(onDragStart = { select() }) { change, amount ->
                    change.consume()
                    drag(amount)
                }
            }
    )
}
