package io.github.mdsadiqueinam.dhikr.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class GoalDataStore(private val context: Context) {
    companion object {
        val GOAL_KEY = intPreferencesKey("daily_goal")
    }

    val goalFlow: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[GOAL_KEY] ?: 100 // Default goal
        }

    suspend fun saveGoal(goal: Int) {
        context.dataStore.edit { preferences ->
            preferences[GOAL_KEY] = goal
        }
    }
}
