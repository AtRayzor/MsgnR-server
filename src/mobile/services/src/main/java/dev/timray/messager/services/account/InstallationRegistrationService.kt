package dev.timray.messager.services.account

import dev.timray.messager.services.local.data.installation.ClientIdStore
import dev.timray.messager.services.remote.data.repositories.RemoteAccountRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.timray.messager.services.state.AccountEvent
import dev.timray.messager.services.state.AppEventPublisher
import dev.zacsweers.metro.Inject

@Inject
class InstallationRegistrationService(
    private val repository: RemoteAccountRepository,
    private val store: ClientIdStore,
    private val publisher: AppEventPublisher,
) {
    suspend fun registerInstallation() {
        when (val response = repository.registerInstallation(store.clientId)) {
            is RepositoryResponse.Error<*> -> {
                publisher.publish(AccountEvent.FetchUserInfoFailed)
            }

            is RepositoryResponse.Success<*> -> {
                publisher.publish(AccountEvent.ClientInstallationRegistrationSuccessful)
            }
        }
    }
}
