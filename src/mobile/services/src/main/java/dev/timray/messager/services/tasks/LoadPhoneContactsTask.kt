package dev.timray.messager.services.tasks

import android.util.Log
import dev.timray.messager.services.contacts.LocalContactListSource
import dev.timray.messager.services.contacts.PhoneContact
import dev.timray.messager.services.local.data.repositories.LocalAddressBookRepository
import dev.timray.messager.services.remote.data.dtos.contacts.MatchContactsQueryDto
import dev.timray.messager.services.remote.data.repositories.RemoteAddressBookRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.ConnectionState
import dev.timray.messager.services.sync.toLocalDTOs
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.flow.Flow

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class LoadPhoneContactsTask(
    private val contactListSource: LocalContactListSource,
    private val remoteRepository: RemoteAddressBookRepository,
    private val localRepository: LocalAddressBookRepository,
) : ConditionalBackgroundTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        contactListSource
            .contactListFlow
            .collect { currentList ->
                if (currentList.isEmpty()) {
                    return@collect
                }
                matchWithRemote(currentList)
            }
    }

    private suspend fun matchWithRemote(contacts: List<PhoneContact>) {
        when (val result = remoteRepository.matchContacts(contacts.mapToDTOs())) {
            is RepositoryResponse.Error -> {
                Log.d(
                    "LoadPhoneContactsTask",
                    "Failed to match the contact list against the remote server.",
                )
            }

            is RepositoryResponse.Success -> {
                localRepository.addContactsFromRemote(result.data.toLocalDTOs())
            }
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state.account is AccountState.Authorized &&
            context.state.connection is ConnectionState.ServerAvailable
}

private fun List<PhoneContact>.mapToDTOs(): List<MatchContactsQueryDto> =
    map { contact ->
        MatchContactsQueryDto(
            number = contact.number,
            email = contact.email,
            displayName = contact.name,
        )
    }
