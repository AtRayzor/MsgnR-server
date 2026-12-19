package dev.timray.messager.services.data.local.preferences

/*class ClientMetadataStore
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
    ) {
        val installationId = Item(stringPreferencesKey(INSTALLATION_ID_KEY))

        inner class Item<T>(
            private val key: Preferences.Key<T>,
        ) {
            private val cachedFlow =
                context
                    .dataStore
                    .data
                    .map { store -> store[key] }
                    .stateIn(coroutineScope, started = SharingStarted.Lazily, initialValue = null)

            fun hasValue() = read() != null

            fun read(): T? = cachedFlow.value

            fun readAsFlow(): Flow<T> = cachedFlow.filterNotNull()

            fun write(value: T) = coroutineScope.launch { context.dataStore.edit { store -> store[key] set value } }

            fun remove() = coroutineScope.launch { context.dataStore.edit { store -> store.remove(key) } }
        }

        private companion object {
            val Context.dataStore by preferencesDataStore(name = "CLIENT_METADATA")

            const val INSTALLATION_ID_KEY = "INSTALLATION_ID"
        }
    }*/
