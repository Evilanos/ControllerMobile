package com.controllermobile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.controllermobile.data.ACCENT_PALETTE
import com.controllermobile.data.Appearance
import com.controllermobile.data.BACKGROUND_PALETTE
import com.controllermobile.data.BackgroundType
import com.controllermobile.data.ButtonShape
import com.controllermobile.data.ButtonStyle
import com.controllermobile.data.MAX_DIM
import com.controllermobile.data.MIN_OPACITY
import com.controllermobile.data.Placements
import com.controllermobile.ui.components.round
import com.controllermobile.ui.theme.AppBackground
import com.controllermobile.ui.theme.AppSurface
import com.controllermobile.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * Pengaturan tampilan controller: bentuk & gaya tombol, warna, transparansi,
 * dan wallpaper. Perubahan langsung terlihat di pratinjau dan langsung disimpan.
 */
@Composable
fun AppearanceScreen(
    style: LayoutStyle,
    placements: Placements,
    appearance: Appearance,
    wallpaper: ImageBitmap?,
    analogTriggers: Boolean,
    onChange: (Appearance) -> Unit,
    onPickImage: () -> Unit,
    onRemoveImage: () -> Unit,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // ------------------------------------------------------------ pratinjau
        Column(
            modifier = Modifier
                .weight(1.15f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Ubah tampilan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = onBack) { Text("Selesai") }
            }
            Text("Pratinjau (${style.name})", color = TextSecondary, fontSize = 12.sp)
            ControllerPreview(style, placements, appearance, wallpaper, analogTriggers)
            TextButton(onClick = { onChange(Appearance(wallpaperVersion = appearance.wallpaperVersion)) }) {
                Text("Kembalikan tampilan bawaan")
            }
        }

        // ------------------------------------------------------------ pengaturan
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Section("Bentuk tombol") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ButtonShape.entries.forEach { shape ->
                        ShapeOption(
                            shape = shape.round(),
                            label = shape.label(),
                            selected = appearance.shape == shape,
                            accent = style.applying(appearance).accent,
                            onClick = { onChange(appearance.copy(shape = shape)) },
                        )
                    }
                }
            }

            Section("Gaya tombol") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ButtonStyle.entries.forEach { s ->
                        FilterChip(
                            selected = appearance.style == s,
                            onClick = { onChange(appearance.copy(style = s)) },
                            label = { Text(s.label()) },
                        )
                    }
                }
            }

            Section("Transparansi tombol · ${(appearance.opacity * 100).roundToInt()}%") {
                Slider(
                    value = appearance.opacity,
                    onValueChange = { onChange(appearance.copy(opacity = it)) },
                    valueRange = MIN_OPACITY..1f,
                )
            }

            ToggleRow("Tampilkan label tombol", appearance.showLabels) {
                onChange(appearance.copy(showLabels = it))
            }

            Section("Warna aksen") {
                SwatchRow(
                    colors = ACCENT_PALETTE,
                    selected = appearance.accent,
                    autoLabel = "Bawaan",
                    onSelect = { onChange(appearance.copy(accent = it)) },
                )
            }

            ToggleRow("Tombol muka satu warna (pakai warna aksen)", appearance.monoFace) {
                onChange(appearance.copy(monoFace = it))
            }

            Section("Latar belakang") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BackgroundType.entries.forEach { type ->
                        FilterChip(
                            selected = appearance.background == type,
                            onClick = {
                                if (type == BackgroundType.IMAGE && wallpaper == null) onPickImage()
                                else onChange(appearance.copy(background = type))
                            },
                            label = { Text(type.label()) },
                        )
                    }
                }
                when (appearance.background) {
                    BackgroundType.LAYOUT -> Text(
                        "Memakai warna bawaan layout ${style.name}.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                    )
                    BackgroundType.COLOR -> SwatchRow(
                        colors = BACKGROUND_PALETTE,
                        selected = appearance.backgroundColor,
                        autoLabel = null,
                        onSelect = { it?.let { c -> onChange(appearance.copy(backgroundColor = c)) } },
                    )
                    BackgroundType.IMAGE -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onPickImage) { Text("Ganti gambar") }
                            TextButton(onClick = onRemoveImage) { Text("Hapus gambar") }
                        }
                        Text(
                            "Gelapkan gambar · ${(appearance.dim * 100).roundToInt()}%",
                            fontSize = 13.sp,
                        )
                        Slider(
                            value = appearance.dim,
                            onValueChange = { onChange(appearance.copy(dim = it)) },
                            valueRange = 0f..MAX_DIM,
                        )
                        Text(
                            "Makin gelap, tombol makin mudah terlihat di atas gambar.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

/** Controller ukuran layar penuh yang diperkecil agar muat di kolom pratinjau. */
@Composable
private fun ControllerPreview(
    style: LayoutStyle,
    placements: Placements,
    appearance: Appearance,
    wallpaper: ImageBitmap?,
    analogTriggers: Boolean,
) {
    val config = LocalConfiguration.current
    val fullW = config.screenWidthDp.dp
    val fullH = config.screenHeightDp.dp
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val scale = maxWidth / fullW
        Box(
            Modifier
                .width(maxWidth)
                .height(fullH * scale)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
        ) {
            Box(
                Modifier
                    .wrapContentSize(Alignment.TopStart, unbounded = true)
                    .requiredSize(fullW, fullH)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
            ) {
                ControllerCanvas(
                    style = style,
                    placements = placements,
                    appearance = appearance,
                    wallpaper = wallpaper,
                    analogTriggers = analogTriggers,
                    manager = null,
                )
            }
            // Pratinjau hanya untuk dilihat, bukan untuk ditekan
            Box(
                Modifier
                    .matchParentSize()
                    .pointerInput(Unit) { detectTapGestures { } }
            )
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        content()
    }
}

@Composable
private fun ToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppSurface, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ShapeOption(
    shape: Shape,
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .border(
                BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else MaterialTheme.colorScheme.outline),
                RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .size(28.dp)
                .background(accent.copy(alpha = if (selected) 0.9f else 0.35f), shape)
        )
        Text(label, fontSize = 11.sp)
    }
}

/** Deretan pilihan warna. [autoLabel] non-null menambah pilihan "bawaan" (nilai null). */
@Composable
private fun SwatchRow(
    colors: List<Int>,
    selected: Int?,
    autoLabel: String?,
    onSelect: (Int?) -> Unit,
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (autoLabel != null) {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text(autoLabel) },
            )
        }
        colors.forEach { argb ->
            val isSelected = selected == argb
            Box(
                Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                        shape = CircleShape,
                    )
                    .clickable { onSelect(argb) }
            )
        }
    }
}

private fun ButtonShape.label() = when (this) {
    ButtonShape.CIRCLE -> "Bulat"
    ButtonShape.ROUNDED -> "Membulat"
    ButtonShape.SQUARE -> "Kotak"
    ButtonShape.HEXAGON -> "Heksagon"
}

private fun ButtonStyle.label() = when (this) {
    ButtonStyle.OUTLINE -> "Garis"
    ButtonStyle.FILLED -> "Isi penuh"
    ButtonStyle.GHOST -> "Transparan"
}

private fun BackgroundType.label() = when (this) {
    BackgroundType.LAYOUT -> "Bawaan"
    BackgroundType.COLOR -> "Warna"
    BackgroundType.IMAGE -> "Gambar"
}
