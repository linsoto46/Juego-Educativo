package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GameProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "mision_digital_progress")

class ProgressRepository(private val context: Context) {

    private object Keys {
        val SCORE = intPreferencesKey("score")
        val UNLOCKED_MISSION = intPreferencesKey("unlocked_mission")
        val COMPLETED_MISSIONS = stringSetPreferencesKey("completed_missions")
        val MISSION_STARS_JSON = stringPreferencesKey("mission_stars_json")
        val EARNED_BADGES = stringSetPreferencesKey("earned_badges")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val HAS_SEEN_INSTRUCTIONS = booleanPreferencesKey("has_seen_instructions")
    }

    val progressFlow: Flow<GameProgress> = context.gameDataStore.data.map { prefs ->
        val completed = prefs[Keys.COMPLETED_MISSIONS]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
        val starsJson = prefs[Keys.MISSION_STARS_JSON] ?: "{}"
        val starsMap = parseStarsJson(starsJson)
        GameProgress(
            score = prefs[Keys.SCORE] ?: 0,
            unlockedMission = (prefs[Keys.UNLOCKED_MISSION] ?: 1).coerceIn(1, 5),
            completedMissions = completed,
            missionStars = starsMap,
            earnedBadges = prefs[Keys.EARNED_BADGES] ?: emptySet(),
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.75f).coerceIn(0f, 1f),
            sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            hasSeenInstructions = prefs[Keys.HAS_SEEN_INSTRUCTIONS] ?: false
        )
    }

    suspend fun saveMissionResult(
        missionId: Int,
        starsEarned: Int,
        pointsEarned: Int,
        badgeId: String
    ) {
        context.gameDataStore.edit { prefs ->
            val currentCompleted = prefs[Keys.COMPLETED_MISSIONS]?.mapNotNull { it.toIntOrNull() }?.toMutableSet() ?: mutableSetOf()
            val prevStarsMap = parseStarsJson(prefs[Keys.MISSION_STARS_JSON] ?: "{}").toMutableMap()
            val prevBestStars = prevStarsMap[missionId] ?: 0

            val isFirstCompletion = !currentCompleted.contains(missionId)
            currentCompleted.add(missionId)
            prevStarsMap[missionId] = maxOf(prevBestStars, starsEarned)

            val prevScore = prefs[Keys.SCORE] ?: 0
            // Recompensar siempre si mejora o primera vez, con bonus moderado si repite
            val scoreDelta = if (isFirstCompletion) pointsEarned else (pointsEarned / 4).coerceAtLeast(10)
            prefs[Keys.SCORE] = prevScore + scoreDelta

            val prevUnlocked = prefs[Keys.UNLOCKED_MISSION] ?: 1
            prefs[Keys.UNLOCKED_MISSION] = maxOf(prevUnlocked, (missionId + 1).coerceAtMost(5))
            prefs[Keys.COMPLETED_MISSIONS] = currentCompleted.map { it.toString() }.toSet()
            prefs[Keys.MISSION_STARS_JSON] = encodeStarsJson(prevStarsMap)

            val badges = prefs[Keys.EARNED_BADGES]?.toMutableSet() ?: mutableSetOf()
            badges.add(badgeId)
            prefs[Keys.EARNED_BADGES] = badges
        }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setSfxEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.SFX_ENABLED] = enabled }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.gameDataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setSfxVolume(volume: Float) {
        context.gameDataStore.edit { it[Keys.SFX_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun markInstructionsSeen() {
        context.gameDataStore.edit { it[Keys.HAS_SEEN_INSTRUCTIONS] = true }
    }

    suspend fun resetProgress() {
        context.gameDataStore.edit { prefs ->
            val keepMusic = prefs[Keys.MUSIC_ENABLED] ?: true
            val keepSfx = prefs[Keys.SFX_ENABLED] ?: true
            val keepMusicVol = prefs[Keys.MUSIC_VOLUME] ?: 0.75f
            val keepSfxVol = prefs[Keys.SFX_VOLUME] ?: 0.85f
            prefs.clear()
            prefs[Keys.MUSIC_ENABLED] = keepMusic
            prefs[Keys.SFX_ENABLED] = keepSfx
            prefs[Keys.MUSIC_VOLUME] = keepMusicVol
            prefs[Keys.SFX_VOLUME] = keepSfxVol
        }
    }

    private fun parseStarsJson(json: String): Map<Int, Int> {
        return try {
            val obj = JSONObject(json)
            buildMap {
                obj.keys().forEach { key ->
                    key.toIntOrNull()?.let { id ->
                        put(id, obj.optInt(key, 0))
                    }
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeStarsJson(map: Map<Int, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k.toString(), v) }
        return obj.toString()
    }
}
