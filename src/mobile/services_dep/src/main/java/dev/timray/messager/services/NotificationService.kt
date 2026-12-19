package dev.timray.messager.services

/*@Singleton
class NotificationService
    @Inject
    constructor(
        private val hubConnectionManagerFactory: HubConnectionManagerFactory,
        private val notificationDispatcher: NotificationRequestDispatcher,
        private val gson: Gson,
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
        private val clientMetadataStore: ClientMetadataStore,
    ) {
        lateinit var hubConnectionManager: HubConnectionManager

        fun initialize() {
            coroutineScope.launch { initializeCore() }
        }

        fun receiveRequest(request: NotificationRequest) {
            notificationDispatcher.dispatch(request)
        }

        @OptIn(ExperimentalUuidApi::class)
        private suspend fun ensureInstallationIdExists(): String? {
            if (clientMetadataStore.installationId.hasValue()) {
                return null
            }

            clientMetadataStore.installationId.write(Uuid.generateV7().toString()).join()

            return clientMetadataStore.installationId.read()
        }

        private suspend fun initializeCore() {
            val installationId = ensureInstallationIdExists() ?: error("The installation id was not successfully stored.")
            hubConnectionManager = hubConnectionManagerFactory.getOrCreate(installationId)

            coroutineScope {
                launch {
                    hubConnectionManager.notificationSharedFlow.collect { request -> receiveRequest(request) }
                }
            }
        }

        private fun mapDataToMessage(data: Map<String, String>): NotificationRequest? {
            val resourceName = data["resourceName"]

            if (resourceName == null) {
                Log.w("NotificationService", "No resource name was included in the notification request data.")
                return null
            }

            val resourceId = data["resourceId"]
            val resourceIds =
                data["resourceIds"]?.let { rIds ->
                    gson.fromJson<List<String>>(rIds, List::class.java)
                }

            return when {
                resourceId != null && resourceIds == null -> {
                    SingleItemNotificationRequest(resourceName, resourceId)
                }

                resourceId == null && resourceIds != null -> {
                    MultipleItemNotificationRequest(resourceName, resourceIds)
                }

                else -> {
                    null
                }
            }
        }
    }*/
