package com.example.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val highScoreKey = intPreferencesKey("high_score")
    private val unlockedRoundKey = intPreferencesKey("unlocked_round")

    val highScore: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[highScoreKey] ?: 0
        }

    val unlockedRound: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[unlockedRoundKey] ?: 1
        }

    suspend fun saveHighScore(score: Int) {
        context.dataStore.edit { preferences ->
            val currentHighScore = preferences[highScoreKey] ?: 0
            if (score > currentHighScore) {
                preferences[highScoreKey] = score
            }
        }
    }

    suspend fun unlockNextRound(currentRound: Int) {
        context.dataStore.edit { preferences ->
            val current = preferences[unlockedRoundKey] ?: 1
            if (currentRound >= current && current < 4) {
                preferences[unlockedRoundKey] = currentRound + 1
            }
        }
    }
}
