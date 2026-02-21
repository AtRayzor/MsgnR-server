package dev.timray.messager.data.credentials

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(name = "auth_credentials")


class CredentialsManager(val context: Context) {
    val refreshToken = Token(stringPreferencesKey(ACCESS_TOKEN))

    inner class Token(private val key: Preferences.Key<String>) {
        private var tokenValue: String? = null

        suspend fun get(): String? {
            if (tokenValue == null) {
                readFromStore()
            }

            return tokenValue
        }

        suspend fun set(value: String) {
            context.dataStore.edit { preferences ->
                preferences[key] = value
            }

            tokenValue = value
        }

        suspend fun remove() {
            context.dataStore.edit { preferences ->
                preferences.remove(key)
            }

            tokenValue = null
        }

        private suspend fun readFromStore() {
            val preferences = context.dataStore.data.first()
            tokenValue = preferences[key]
        }

    }

    companion object {
        const val ACCESS_TOKEN: String = "messager_access_token"
    }
}