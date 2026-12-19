package dev.timray.messager.data.security

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.byteArrayPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.security.AuthenticationToken
import dev.timray.messager.services.security.RefreshTokenStore
import dev.timray.messager.services.security.readAndValidateToken
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.newCoroutineContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.inject.Inject

private val Context.dataStore by preferencesDataStore(name = "auth_credentials")

class RefreshTokenStoreImpl
    @Inject
    constructor(
        @AppCoroutineScope coroutineScope: CoroutineScope,
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
        @ApplicationContext val context: Context,
    ) : RefreshTokenStore {
        @OptIn(ExperimentalCoroutinesApi::class)
        private val storeScope = CoroutineScope(coroutineScope.newCoroutineContext(dispatcher))
        private val serializer = ByteSerializer()

        val refreshToken = Token(byteArrayPreferencesKey(REFRESH_TOKEN))

        override val refreshTokenFlow: Flow<AuthenticationToken>
            get() =
                refreshToken
                    .getFlow()
                    .map { token ->

                        when (token) {
                            is String -> readAndValidateToken(token)
                            null -> AuthenticationToken.None
                        }
                    }

        override fun setToken(token: String) {
            refreshToken.set(token)
        }

        override fun removeToken() {
            refreshToken.remove()
        }

        inner class Token(
            private val key: Preferences.Key<ByteArray>,
        ) {
            fun getFlow(): Flow<String?> = readFromStore()

            fun set(value: String) {
                writeToStore(value)
            }

            fun remove() =
                storeScope.launch {
                    context.dataStore.edit { preferences ->
                        preferences.remove(key)
                    }
                }

            private fun writeToStore(value: String) =
                storeScope.launch {
                    val stream = ByteArrayOutputStream()
                    serializer.writeTo(value.toByteArray(), stream)

                    context.dataStore.edit { preferences ->
                        preferences[key] = stream.toByteArray()
                    }
                }

            private fun readFromStore(): Flow<String?> =
                context.dataStore.data
                    .map { store ->
                        val bytes = store[key] ?: return@map null

                        decodeToken(bytes)
                    }.shareIn(storeScope, started = SharingStarted.Lazily)
                    .distinctUntilChanged()

            private suspend fun decodeToken(bytes: ByteArray): String {
                val stream = ByteArrayInputStream(bytes)
                val decryptedBytes = serializer.readFrom(stream)

                return decryptedBytes.decodeToString()
            }
        }

        companion object {
            const val REFRESH_TOKEN: String = "messager_refresh_token"
        }
    }
