package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "liquidchat_prefs")

class SessionStore(private val context: Context) {
    private val keyUserId = stringPreferencesKey("current_user_id")
    private val keyDarkGlass = booleanPreferencesKey("dark_glass_theme")
    private val keyAutoReply = booleanPreferencesKey("demo_auto_reply")

    val currentUserId: Flow<String?> = context.sessionDataStore.data.map { it[keyUserId] }
    val darkGlassTheme: Flow<Boolean> = context.sessionDataStore.data.map { it[keyDarkGlass] ?: false }
    val autoReplyEnabled: Flow<Boolean> = context.sessionDataStore.data.map { it[keyAutoReply] ?: true }

    suspend fun setCurrentUserId(uid: String?) {
        context.sessionDataStore.edit { prefs ->
            if (uid.isNullOrBlank()) prefs.remove(keyUserId) else prefs[keyUserId] = uid
        }
    }

    suspend fun setDarkGlassTheme(dark: Boolean) {
        context.sessionDataStore.edit { prefs -> prefs[keyDarkGlass] = dark }
    }

    suspend fun setAutoReplyEnabled(enabled: Boolean) {
        context.sessionDataStore.edit { prefs -> prefs[keyAutoReply] = enabled }
    }
}
