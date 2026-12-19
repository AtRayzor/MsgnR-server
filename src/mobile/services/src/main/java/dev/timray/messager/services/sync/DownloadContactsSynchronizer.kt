package dev.timray.messager.services.sync

import android.util.Log
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.LocalCreateContactDto
import dev.timray.messager.services.local.data.repositories.LocalAddressBookRepository
import dev.timray.messager.services.local.data.repositories.LocalSyncRepository
import dev.timray.messager.services.remote.data.dtos.contacts.ContactQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactsBulkQueryDto
import dev.timray.messager.services.remote.data.repositories.RemoteAddressBookRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<DownloadSynchronizer>())
class DownloadContactsSynchronizer(
    private val remoteRepository: RemoteAddressBookRepository,
    private val localRepository: LocalAddressBookRepository,
    private val syncRepository: LocalSyncRepository,
) : DownloadSynchronizer {
    override suspend fun execute() {
        try {
            syncRepository
                .queryLastRemoteSourcedSyncTime(SyncEntityType.CONTACT)
                .let { syncTime ->
                    when (
                        val result =
                            remoteRepository.contactsBulkQuery(
                                ContactsBulkQueryDto(syncTime ?: 0),
                            )
                    ) {
                        is RepositoryResponse.Error<*> -> {
                            Log.d(
                                "ContactRemoteSyncWorker",
                                "Sync contacts from remote API endpoint failed.",
                            )
                        }

                        is RepositoryResponse.Success -> {
                            localRepository.addContactsFromRemote(result.data.toLocalDTOs())
                        }
                    }
                }
        } catch (tr: Throwable) {
            coroutineScope {
                if (tr is CancellationException) {
                    ensureActive()
                }
            }

            Log.d(
                "ContactRemoteSyncWorker",
                "Work failed due to a runtime exception.",
                tr,
            )
        }
    }
}

fun ContactQueryResponseDto.toLocalDTO(): LocalCreateContactDto =
    LocalCreateContactDto(
        resourceId = id,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = givenName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
        fallbackColor = fallbackColor,
    )

fun List<ContactQueryResponseDto>.toLocalDTOs(): List<LocalCreateContactDto> =
    map { dto ->
        with(dto) { toLocalDTO() }
    }
