package com.controllermobile.data

import org.json.JSONObject

/** Kontrol di layar yang posisinya bisa diatur pengguna. */
enum class ControlId {
    LT, LB, RB, RT,
    LEFT_STICK, DPAD,
    FACE, RIGHT_STICK,
    HOME, BACK, START, L3, R3,
}

/**
 * Posisi titik tengah kontrol sebagai pecahan dari lebar/tinggi area
 * controller (0..1), jadi tetap proporsional di HP dengan ukuran layar berbeda.
 */
data class Placement(val x: Float, val y: Float, val scale: Float = 1f)

typealias Placements = Map<ControlId, Placement>

const val MIN_SCALE = 0.6f
const val MAX_SCALE = 1.6f

fun defaultPlacements(layout: ControllerLayout): Placements {
    val common = mapOf(
        ControlId.LT to Placement(0.07f, 0.10f),
        ControlId.LB to Placement(0.20f, 0.08f),
        ControlId.RB to Placement(0.80f, 0.08f),
        ControlId.RT to Placement(0.93f, 0.10f),
        ControlId.FACE to Placement(0.86f, 0.42f),
        ControlId.RIGHT_STICK to Placement(0.68f, 0.76f),
        ControlId.HOME to Placement(0.50f, 0.36f),
        ControlId.BACK to Placement(0.42f, 0.52f),
        ControlId.START to Placement(0.58f, 0.52f),
        ControlId.L3 to Placement(0.45f, 0.68f),
        ControlId.R3 to Placement(0.55f, 0.68f),
    )
    val left = when (layout) {
        // Xbox & Switch Pro: stik kiri di atas, D-pad di bawah
        ControllerLayout.XBOX, ControllerLayout.SWITCH -> mapOf(
            ControlId.LEFT_STICK to Placement(0.14f, 0.42f),
            ControlId.DPAD to Placement(0.32f, 0.76f),
        )
        // PlayStation: D-pad di atas, stik kiri di bawah
        ControllerLayout.PLAYSTATION -> mapOf(
            ControlId.DPAD to Placement(0.14f, 0.42f),
            ControlId.LEFT_STICK to Placement(0.32f, 0.76f),
        )
    }
    return common + left
}

fun Placements.toJson(): String {
    val root = JSONObject()
    forEach { (id, p) ->
        root.put(
            id.name,
            JSONObject()
                .put("x", p.x.toDouble())
                .put("y", p.y.toDouble())
                .put("s", p.scale.toDouble()),
        )
    }
    return root.toString()
}

/** Baca JSON tersimpan; kontrol yang tidak ada / rusak memakai posisi default. */
fun placementsFromJson(json: String?, defaults: Placements): Placements {
    if (json == null) return defaults
    val root = runCatching { JSONObject(json) }.getOrNull() ?: return defaults
    return defaults.mapValues { (id, def) ->
        val o = root.optJSONObject(id.name) ?: return@mapValues def
        Placement(
            x = o.optDouble("x", def.x.toDouble()).toFloat().coerceIn(0f, 1f),
            y = o.optDouble("y", def.y.toDouble()).toFloat().coerceIn(0f, 1f),
            scale = o.optDouble("s", def.scale.toDouble()).toFloat().coerceIn(MIN_SCALE, MAX_SCALE),
        )
    }
}
