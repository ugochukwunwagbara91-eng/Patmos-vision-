package com.example.engine

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppMode
import com.example.data.model.VisualStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.patmosDataStore: DataStore<Preferences> by preferencesDataStore(name = "patmos_prefs")

data class UserPreferences(
    val creatorModeEnabled: Boolean = false,
    val autoPublishEnabled: Boolean = false, // OFF by default per spec
    val globalVisualStyle: VisualStyle = VisualStyle.CLASSICAL_SACRED,
    val fontScale: Float = 1f,
    val highContrast: Boolean = false,
    val reduceMotion: Boolean = false,
    val animationsEnabled: Boolean = true,
    val ambientVisualsEnabled: Boolean = true,
    val ttsSpeed: Float = 0.92f,
    val narrationVolume: Float = 0.9f,
    val ambientVolume: Float = 0.35f,
    val isMuted: Boolean = false,
    val showCaptions: Boolean = true,
    val activeMode: AppMode = AppMode.WALK,
    val visitedProphetPortals: Set<String> = emptySet()
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val CREATOR_MODE = booleanPreferencesKey("creator_mode")
        val AUTO_PUBLISH = booleanPreferencesKey("auto_publish")
        val VISUAL_STYLE = stringPreferencesKey("visual_style")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val AMBIENT_VISUALS = booleanPreferencesKey("ambient_visuals")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val NARRATION_VOL = floatPreferencesKey("narration_vol")
        val AMBIENT_VOL = floatPreferencesKey("ambient_vol")
        val MUTED = booleanPreferencesKey("muted")
        val SHOW_CAPTIONS = booleanPreferencesKey("show_captions")
        val ACTIVE_MODE = stringPreferencesKey("active_mode")
        val VISITED_PROPHET_PORTALS = stringSetPreferencesKey("visited_prophet_portals")
    }

    val preferences: Flow<UserPreferences> = context.patmosDataStore.data.map { p ->
        UserPreferences(
            creatorModeEnabled = p[Keys.CREATOR_MODE] ?: false,
            autoPublishEnabled = p[Keys.AUTO_PUBLISH] ?: false,
            globalVisualStyle = VisualStyle.fromString(p[Keys.VISUAL_STYLE] ?: VisualStyle.CLASSICAL_SACRED.name),
            fontScale = p[Keys.FONT_SCALE] ?: 1f,
            highContrast = p[Keys.HIGH_CONTRAST] ?: false,
            reduceMotion = p[Keys.REDUCE_MOTION] ?: false,
            animationsEnabled = p[Keys.ANIMATIONS_ENABLED] ?: true,
            ambientVisualsEnabled = p[Keys.AMBIENT_VISUALS] ?: true,
            ttsSpeed = p[Keys.TTS_SPEED] ?: 0.92f,
            narrationVolume = p[Keys.NARRATION_VOL] ?: 0.9f,
            ambientVolume = p[Keys.AMBIENT_VOL] ?: 0.35f,
            isMuted = p[Keys.MUTED] ?: false,
            showCaptions = p[Keys.SHOW_CAPTIONS] ?: true,
            activeMode = AppMode.entries.firstOrNull { it.name == p[Keys.ACTIVE_MODE] } ?: AppMode.WALK,
            visitedProphetPortals = p[Keys.VISITED_PROPHET_PORTALS] ?: emptySet()
        )
    }

    suspend fun setCreatorMode(enabled: Boolean) { context.patmosDataStore.edit { it[Keys.CREATOR_MODE] = enabled } }
    suspend fun setAutoPublish(enabled: Boolean) { context.patmosDataStore.edit { it[Keys.AUTO_PUBLISH] = enabled } }
    suspend fun setVisualStyle(style: VisualStyle) { context.patmosDataStore.edit { it[Keys.VISUAL_STYLE] = style.name } }
    suspend fun setFontScale(scale: Float) { context.patmosDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.45f) } }
    suspend fun setHighContrast(enabled: Boolean) { context.patmosDataStore.edit { it[Keys.HIGH_CONTRAST] = enabled } }
    suspend fun setReduceMotion(enabled: Boolean) { context.patmosDataStore.edit { it[Keys.REDUCE_MOTION] = enabled } }
    suspend fun setAnimationsEnabled(enabled: Boolean) { context.patmosDataStore.edit { it[Keys.ANIMATIONS_ENABLED] = enabled } }
    suspend fun setAmbientVisuals(enabled: Boolean) { context.patmosDataStore.edit { it[Keys.AMBIENT_VISUALS] = enabled } }
    suspend fun setTtsSpeed(speed: Float) { context.patmosDataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.5f, 2.0f) } }
    suspend fun setNarrationVolume(v: Float) { context.patmosDataStore.edit { it[Keys.NARRATION_VOL] = v.coerceIn(0f, 1f) } }
    suspend fun setAmbientVolume(v: Float) { context.patmosDataStore.edit { it[Keys.AMBIENT_VOL] = v.coerceIn(0f, 1f) } }
    suspend fun setMuted(muted: Boolean) { context.patmosDataStore.edit { it[Keys.MUTED] = muted } }
    suspend fun setShowCaptions(show: Boolean) { context.patmosDataStore.edit { it[Keys.SHOW_CAPTIONS] = show } }
    suspend fun setActiveMode(mode: AppMode) { context.patmosDataStore.edit { it[Keys.ACTIVE_MODE] = mode.name } }
    suspend fun markProphetPortalVisited(portalId: String) {
        context.patmosDataStore.edit { prefs ->
            val current = prefs[Keys.VISITED_PROPHET_PORTALS] ?: emptySet()
            prefs[Keys.VISITED_PROPHET_PORTALS] = current + portalId
        }
    }
}
