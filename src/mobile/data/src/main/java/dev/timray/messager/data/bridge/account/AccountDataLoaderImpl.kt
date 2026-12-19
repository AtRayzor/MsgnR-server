package dev.timray.messager.data.bridge.account

import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.data.local.repositories.InternalLocalUserRepository
import dev.timray.messager.data.remote.contracts.accounts.NewUserInfoQueryResponse
import dev.timray.messager.data.remote.contracts.accounts.UpdatedUserInfoQueryResponse
import dev.timray.messager.data.remote.repositories.InternalRemoteAccountRepository
import dev.timray.messager.services.account.AccountDataLoader
import dev.timray.messager.services.events.EventBroker
import dev.timray.messager.services.events.EventDispatcher
import dev.timray.messager.services.events.UserInfoEvent
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesBinding(AppScope::class, binding = binding<AccountDataLoader>())
internal class AccountDataLoaderImpl(
    private val remoteRepository: InternalRemoteAccountRepository,
    private val localRepository: InternalLocalUserRepository,
    private val eventDispatcher: EventDispatcher,
) : AccountDataLoader {
    override suspend fun loadNew() {
        when (val response = remoteRepository.queryNewUserInfo()) {
            is RepositoryResponse.Error<*> -> {
                eventDispatcher.dispatch(UserInfoEvent.UserInfoNotFound)
            }

            is RepositoryResponse.Success<NewUserInfoQueryResponse> -> {
                val dto = response.data
                localRepository.insertUser(dto)

               /* when (dto.accountStatus) {
                    AccountStatus.Created -> TODO()
                    AccountStatus.Active, AccountStatus.Suspended -> TODO()
                }*/
            }
        }
    }

    override suspend fun loadUpdated() {
        when (val response = remoteRepository.queryUpdatedUserInfo()) {
            is RepositoryResponse.Error<*> -> {}

            is RepositoryResponse.Success<UpdatedUserInfoQueryResponse> -> {
                localRepository.updateUser(response.data)
            }
        }
    }
}
