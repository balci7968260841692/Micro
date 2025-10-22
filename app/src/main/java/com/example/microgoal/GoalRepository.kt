package com.example.microgoal

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "micro_goal")

class GoalRepository(private val context: Context) {

    data class GoalEntry(val goal: String, val done: Boolean)

    fun observeAll(): Flow<Map<String, GoalEntry>> {
        return context.dataStore.data.map { preferences ->
            val entries = mutableMapOf<String, GoalEntry>()
            preferences.asMap().forEach { (key, value) ->
                val prefKey = key as? Preferences.Key<*> ?: return@forEach
                val name = prefKey.name
                if (name.startsWith(ENTRY_PREFIX)) {
                    val dateKey = name.removePrefix(ENTRY_PREFIX)
                    val raw = value as? String ?: return@forEach
                    entries[dateKey] = parse(raw)
                }
            }
            entries
        }
    }

    suspend fun updateGoal(dateKey: String, goal: String) {
        val key = stringPreferencesKey(ENTRY_PREFIX + dateKey)
        context.dataStore.edit { prefs ->
            val existing = prefs[key]?.let(::parse) ?: GoalEntry(goal = "", done = false)
            prefs[key] = serialize(existing.copy(goal = goal))
        }
    }

    suspend fun setDone(dateKey: String, done: Boolean) {
        val key = stringPreferencesKey(ENTRY_PREFIX + dateKey)
        context.dataStore.edit { prefs ->
            val existing = prefs[key]?.let(::parse) ?: GoalEntry(goal = "", done = false)
            prefs[key] = serialize(existing.copy(done = done))
        }
    }

    suspend fun clear(dateKey: String) {
        val key = stringPreferencesKey(ENTRY_PREFIX + dateKey)
        context.dataStore.edit { prefs ->
            prefs[key] = serialize(GoalEntry(goal = "", done = false))
        }
    }

    suspend fun ensureDayInitialized(dateKey: String) {
        val key = stringPreferencesKey(ENTRY_PREFIX + dateKey)
        context.dataStore.edit { prefs ->
            if (prefs[key] == null) {
                prefs[key] = serialize(GoalEntry(goal = "", done = false))
            }
        }
    }

    private fun parse(value: String): GoalEntry {
        val separatorIndex = value.lastIndexOf(DELIMITER)
        return if (separatorIndex >= 0) {
            val goal = value.substring(0, separatorIndex)
            val doneString = value.substring(separatorIndex + 1)
            GoalEntry(goal = goal, done = doneString.toBoolean())
        } else {
            GoalEntry(goal = value, done = false)
        }
    }

    private fun serialize(entry: GoalEntry): String {
        return entry.goal + DELIMITER + entry.done.toString()
    }

    companion object {
        private const val ENTRY_PREFIX = "entry:"
        private const val DELIMITER = "|"
    }
}
