package dev.timray.messager.data.local.auth

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.byteArrayPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.account.RefreshTokenStore
import dev.timray.messager.services.account.TokenResult
import dev.timray.messager.utils.newCoroutineScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

private val Context.dataStore by preferencesDataStore(name = "auth_credentials")

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
class RefreshTokenStoreImpl(
    @AppCoroutineScope coroutineScope: CoroutineScope,
    @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    val context: Context,
) : RefreshTokenStore {
    private val storeScope = coroutineScope.newCoroutineScope(dispatcher)
    private val serializer = ByteSerializer()

    val refreshToken = Token(byteArrayPreferencesKey(REFRESH_TOKEN))

    override val refreshTokenFlow: Flow<TokenResult>
        get() =
            refreshToken
                .getFlow()
                .distinctUntilChanged()
                .map { token ->
                    when {
                        token != null -> TokenResult.Found(token)
                        else -> TokenResult.None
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
