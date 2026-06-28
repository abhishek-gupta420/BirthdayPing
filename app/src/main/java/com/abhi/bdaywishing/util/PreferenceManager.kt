package com.abhi.bdaywishing.util

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class PreferenceManager @Inject constructor(private val context: Context) {

    companion object {
        val SCHEDULE_HOUR = intPreferencesKey("schedule_hour")
        val SCHEDULE_MINUTE = intPreferencesKey("schedule_minute")
    }

    val scheduleHour: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[SCHEDULE_HOUR] ?: 7 // Default 7 AM
    }

    val scheduleMinute: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[SCHEDULE_MINUTE] ?: 0
    }

    suspend fun updateScheduleTime(hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[SCHEDULE_HOUR] = hour
            preferences[SCHEDULE_MINUTE] = minute
        }
    }
}
