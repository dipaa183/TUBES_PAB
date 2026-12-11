package com.ikiloh.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ikiloh_session")

class TokenStore(private val context: Context) {

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val ROLE = stringPreferencesKey("role")
        val NAME = stringPreferencesKey("name")
    }

    val token: Flow<String?> = context.dataStore.data.map { it[Keys.TOKEN] }
    val role: Flow<String?> = context.dataStore.data.map { it[Keys.ROLE] }
    val name: Flow<String?> = context.dataStore.data.map { it[Keys.NAME] }

    suspend fun save(token: String, role: String, name: String) {
        context.dataStore.edit {
            it[Keys.TOKEN] = token
            it[Keys.ROLE] = role
            it[Keys.NAME] = name
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
    suspend fun saveName(name: String) {
        context.dataStore.edit { it[Keys.NAME] = name }
    }
}