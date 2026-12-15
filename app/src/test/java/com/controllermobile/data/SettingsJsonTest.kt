package com.controllermobile.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsJsonTest {

    @Test
    fun appearanceRoundTrip() {
        val original = Appearance(
            shape = ButtonShape.HEXAGON,
            style = ButtonStyle.FILLED,
            opacity = 0.55f,
            accent = ACCENT_PALETTE[2],
            monoFace = true,
            showLabels = false,
            background = BackgroundType.IMAGE,
            backgroundColor = BACKGROUND_PALETTE[3],
            dim = 0.5f,
            wallpaperVersion = 1_734_000_000_000L,
        )
        assertEquals(original, appearanceFromJson(original.toJson()))
    }

    @Test
    fun appearanceDefaultAccentSurvivesRoundTrip() {
        assertEquals(null, appearanceFromJson(Appearance().toJson()).accent)
    }

    @Test
    fun invalidAppearanceFallsBackToDefaults() {
        assertEquals(Appearance(), appearanceFromJson(null))
        assertEquals(Appearance(), appearanceFromJson("bukan json"))
        val clamped = appearanceFromJson("""{"opacity":5,"dim":-1,"shape":"STAR"}""")
        assertEquals(1f, clamped.opacity)
        assertEquals(0f, clamped.dim)
        assertEquals(ButtonShape.CIRCLE, clamped.shape)
    }

    @Test
    fun everyLayoutHasAPlacementForEveryControl() {
        ControllerLayout.entries.forEach { layout ->
            assertEquals("$layout", ControlId.entries.toSet(), defaultPlacements(layout).keys)
        }
    }

    @Test
    fun placementsRoundTrip() {
        val defaults = defaultPlacements(ControllerLayout.SWITCH)
        val moved = defaults + (ControlId.FACE to Placement(0.5f, 0.5f, 1.3f))
        assertEquals(moved, placementsFromJson(moved.toJson(), defaults))
    }
}
