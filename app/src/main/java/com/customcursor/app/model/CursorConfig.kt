package com.customcursor.app.model

import android.graphics.Color

enum class CursorSet(val label: String) { MAC("macOS 26"), WINDOWS("Windows 11") }

enum class CursorShape(val label: String) {
    ARROW("Arrow"), TEXT("I-Beam"), HAND("Hand"), CROSSHAIR("Crosshair"),
    CIRCLE("Circle"), DIAMOND("Diamond"), STAR("Star")
}

data class CursorConfig(
    val preset: CursorSet = CursorSet.MAC,
    val shape: CursorShape = CursorShape.ARROW,
    val sizeDp: Float = 32f,
    val fillColorArgb: Int = Color.BLACK,
    val borderColorArgb: Int = Color.WHITE,
    val borderThicknessDp: Float = 1.25f,
    val opacity: Float = 1f
) {
    fun styled(set: CursorSet, state: CursorShape): CursorConfig {
        val dark = state == CursorShape.TEXT || (set == CursorSet.MAC && state != CursorShape.HAND)
        return copy(
            preset = set, shape = state,
            fillColorArgb = if (dark) Color.BLACK else Color.WHITE,
            borderColorArgb = if (dark) Color.WHITE else Color.BLACK,
            borderThicknessDp = if (set == CursorSet.MAC) 1.25f else 1f,
            opacity = 1f
        )
    }
}
