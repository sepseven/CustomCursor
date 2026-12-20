package com.customcursor.app.model

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.cursorStore by preferencesDataStore(name = "cursor_prefs")
private val presetKey = stringPreferencesKey("preset")
private val shapeKey = stringPreferencesKey("shape")
private val sizeKey = floatPreferencesKey("size")
private val fillKey = intPreferencesKey("fill_color")
private val borderKey = intPreferencesKey("border_color")
private val widthKey = floatPreferencesKey("border_thickness")
private val opacityKey = floatPreferencesKey("opacity")

val Context.savedCursor get() = cursorStore.data.map { p ->
    val defaults = CursorConfig()
    CursorConfig(
        preset = CursorSet.entries.find { it.name == p[presetKey] } ?: defaults.preset,
        shape = CursorShape.entries.find { it.name == p[shapeKey] } ?: defaults.shape,
        sizeDp = p[sizeKey] ?: defaults.sizeDp,
        fillColorArgb = p[fillKey] ?: defaults.fillColorArgb,
        borderColorArgb = p[borderKey] ?: defaults.borderColorArgb,
        borderThicknessDp = p[widthKey] ?: defaults.borderThicknessDp,
        opacity = p[opacityKey] ?: defaults.opacity
    )
}

suspend fun Context.saveCursor(c: CursorConfig) {
    cursorStore.edit { p ->
        p[presetKey] = c.preset.name
        p[shapeKey] = c.shape.name
        p[sizeKey] = c.sizeDp
        p[fillKey] = c.fillColorArgb
        p[borderKey] = c.borderColorArgb
        p[widthKey] = c.borderThicknessDp
        p[opacityKey] = c.opacity
    }
}
