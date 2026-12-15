package com.customcursor.app.model

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.cursorConfigDataStore by preferencesDataStore(name = "cursor_prefs")

object CursorConfigStore {
    private val shapeKey = stringPreferencesKey("shape")
    private val sizeKey = floatPreferencesKey("size")
    private val fillColorKey = intPreferencesKey("fill_color")
    private val borderColorKey = intPreferencesKey("border_color")
    private val borderThicknessKey = floatPreferencesKey("border_thickness")
    private val opacityKey = floatPreferencesKey("opacity")
    private val enabledKey = booleanPreferencesKey("enabled")

    suspend fun read(context: Context): CursorConfig {
        val preferences = context.cursorConfigDataStore.data.first()
        val defaults = CursorConfig()
        return CursorConfig(
            shape = CursorShape.entries.find { it.name == preferences[shapeKey] }
                ?: defaults.shape,
            sizeDp = preferences[sizeKey] ?: defaults.sizeDp,
            fillColorArgb = preferences[fillColorKey] ?: defaults.fillColorArgb,
            borderColorArgb = preferences[borderColorKey] ?: defaults.borderColorArgb,
            borderThicknessDp = preferences[borderThicknessKey] ?: defaults.borderThicknessDp,
            opacity = preferences[opacityKey] ?: defaults.opacity,
            isEnabled = preferences[enabledKey] ?: defaults.isEnabled
        )
    }

    suspend fun save(context: Context, config: CursorConfig) {
        context.cursorConfigDataStore.edit { preferences ->
            preferences[shapeKey] = config.shape.name
            preferences[sizeKey] = config.sizeDp
            preferences[fillColorKey] = config.fillColorArgb
            preferences[borderColorKey] = config.borderColorArgb
            preferences[borderThicknessKey] = config.borderThicknessDp
            preferences[opacityKey] = config.opacity
            preferences[enabledKey] = config.isEnabled
        }
    }
}
