package com.controllermobile.data

import org.json.JSONObject

enum class ButtonShape { CIRCLE, ROUNDED, SQUARE, HEXAGON }

enum class ButtonStyle { OUTLINE, FILLED, GHOST }

enum class BackgroundType { LAYOUT, COLOR, IMAGE }

/** Tampilan controller yang bisa diatur pengguna (berlaku untuk semua layout). */
data class Appearance(
    val shape: ButtonShape = ButtonShape.CIRCLE,
    val style: ButtonStyle = ButtonStyle.OUTLINE,
    /** Transparansi kontrol, [MIN_OPACITY]..1 */
    val opacity: Float = 1f,
    /** Warna aksen ARGB; null = ikut warna bawaan layout. */
    val accent: Int? = null,
    /** Semua tombol muka memakai warna aksen. */
    val monoFace: Boolean = false,
    val showLabels: Boolean = true,
    val background: BackgroundType = BackgroundType.LAYOUT,
    val backgroundColor: Int = BACKGROUND_PALETTE.first(),
    /** Seberapa gelap lapisan di atas wallpaper gambar, 0..[MAX_DIM] */
    val dim: Float = 0.35f,
    /** Berubah tiap kali gambar wallpaper diganti, untuk memuat ulang gambar. */
    val wallpaperVersion: Long = 0L,
)

const val MIN_OPACITY = 0.3f
const val MAX_DIM = 0.8f

val ACCENT_PALETTE: List<Int> = listOf(
    0xFF4F8CFF, 0xFF3FBF4A, 0xFFFF4554, 0xFFFFC94D, 0xFF00C3E3,
    0xFFB388FF, 0xFFFF8A3D, 0xFFF48FC8, 0xFFE6E8EB,
).map { it.toInt() }

val BACKGROUND_PALETTE: List<Int> = listOf(
    0xFF0E1116, 0xFF000000, 0xFF0F1A14, 0xFF0D1424, 0xFF1C1028,
    0xFF261414, 0xFF10201F, 0xFF2A2F3A,
).map { it.toInt() }

fun Appearance.toJson(): String = JSONObject()
    .put("shape", shape.name)
    .put("style", style.name)
    .put("opacity", opacity.toDouble())
    .apply { accent?.let { put("accent", it) } }
    .put("monoFace", monoFace)
    .put("showLabels", showLabels)
    .put("background", background.name)
    .put("backgroundColor", backgroundColor)
    .put("dim", dim.toDouble())
    .put("wallpaperVersion", wallpaperVersion)
    .toString()

fun appearanceFromJson(json: String?): Appearance {
    val d = Appearance()
    val o = json?.let { runCatching { JSONObject(it) }.getOrNull() } ?: return d
    return Appearance(
        shape = enumValueOrDefault(o.optString("shape"), d.shape),
        style = enumValueOrDefault(o.optString("style"), d.style),
        opacity = o.optDouble("opacity", d.opacity.toDouble()).toFloat().coerceIn(MIN_OPACITY, 1f),
        accent = if (o.has("accent")) o.optInt("accent") else null,
        monoFace = o.optBoolean("monoFace", d.monoFace),
        showLabels = o.optBoolean("showLabels", d.showLabels),
        background = enumValueOrDefault(o.optString("background"), d.background),
        backgroundColor = o.optInt("backgroundColor", d.backgroundColor),
        dim = o.optDouble("dim", d.dim.toDouble()).toFloat().coerceIn(0f, MAX_DIM),
        wallpaperVersion = o.optLong("wallpaperVersion", d.wallpaperVersion),
    )
}

private inline fun <reified T : Enum<T>> enumValueOrDefault(name: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == name } ?: default
