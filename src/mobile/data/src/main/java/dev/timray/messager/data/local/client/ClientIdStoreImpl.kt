package dev.timray.messager.data.local.client

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.byteArrayPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.local.data.installation.ClientIdStore
import dev.timray.messager.utils.base64UrlSafeEncode
import dev.timray.messager.utils.newCoroutineScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private val Context.dataStore by preferencesDataStore(name = "client_id")

@ContributesBinding(AppScope::class, binding = binding<ClientIdStore>())
@SingleIn(AppScope::class)
class ClientIdStoreImpl(
    @AppCoroutineScope coroutineScope: CoroutineScope,
    @IOCoroutineDispatcher dispatcher: CoroutineDispatcher,
    private val context: Context,
) : ClientIdStore {
    private val storeScope = coroutineScope.newCoroutineScope(dispatcher)

    private val id = Id(byteArrayPreferencesKey(CLIENT_ID_KEY))
    override val nullableIdFlow: Flow<String?> = id.getFlow()

    override val idFlow: Flow<String>
        get() = nullableIdFlow.filterNotNull()

    override val clientId: String
        get() = id.get() ?: error("The client id was never created.")

    override val isLoaded: Boolean
        get() = id.get() != null

    init {
        generateId()
    }

    inner class Id(
        private val key: Preferences.Key<ByteArray>,
    ) {
        private val idState =
            readFromStore()
                .distinctUntilChanged()
                .stateIn(storeScope, started = SharingStarted.Lazily, null)

        fun get(): String? = idState.value

        fun getFlow(): Flow<String?> = idState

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
                context.dataStore.edit { preferences ->
                    preferences[key] = value.toByteArray()
                }
            }

        private fun readFromStore(): Flow<String?> =
            context.dataStore.data
                .map { store ->
                    val bytes = store[key] ?: return@map null
                    bytes.decodeToString()
                }.distinctUntilChanged()
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun generateId() {
        id.get().also { retrievedId ->
            if (retrievedId == null) {
                id.set(base64UrlSafeEncode(Uuid.generateV7().toByteArray()))
            }
        }
    }

    private companion object {
        const val CLIENT_ID_KEY = "CLIENT_ID"
    }
}
