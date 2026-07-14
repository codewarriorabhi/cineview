package com.example.cineview.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore("settings")

@Singleton
class SettingsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    object Keys {
        val THEME_MODE = intPreferencesKey("theme_mode") // 0: System, 1: Light, 2: Dark
        val SUBTITLE_SIZE = floatPreferencesKey("subtitle_size")
        val SUBTITLE_COLOR = intPreferencesKey("subtitle_color")
        val AUTO_PLAY = booleanPreferencesKey("auto_play")
        val BACKGROUND_PLAY = booleanPreferencesKey("background_play")
        val GESTURES_ENABLED = booleanPreferencesKey("gestures_enabled")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { preferences ->
        UserSettings(
            themeMode = preferences[Keys.THEME_MODE] ?: 0,
            subtitleSize = preferences[Keys.SUBTITLE_SIZE] ?: 16f,
            subtitleColor = preferences[Keys.SUBTITLE_COLOR] ?: 0xFFFFFFFF.toInt(),
            autoPlay = preferences[Keys.AUTO_PLAY] ?: true,
            backgroundPlay = preferences[Keys.BACKGROUND_PLAY] ?: false,
            gesturesEnabled = preferences[Keys.GESTURES_ENABLED] ?: true
        )
    }

    suspend fun updateThemeMode(mode: Int) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun updateSubtitleSize(size: Float) {
        context.dataStore.edit { it[Keys.SUBTITLE_SIZE] = size }
    }

    suspend fun updateAutoPlay(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_PLAY] = enabled }
    }
    
    suspend fun updateBackgroundPlay(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BACKGROUND_PLAY] = enabled }
    }

    suspend fun updateGesturesEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GESTURES_ENABLED] = enabled }
    }
}

data class UserSettings(
    val themeMode: Int,
    val subtitleSize: Float,
    val subtitleColor: Int,
    val autoPlay: Boolean,
    val backgroundPlay: Boolean,
    val gesturesEnabled: Boolean
)
