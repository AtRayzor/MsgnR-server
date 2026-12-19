package dev.timray.messager.data.remote.repositories

import dev.timray.messager.data.remote.contracts.accounts.NewUserInfoQueryResponse
import dev.timray.messager.data.remote.contracts.accounts.UpdatedUserInfoQueryResponse
import dev.timray.messager.services.remote.data.repositories.RemoteAccountRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse

internal interface InternalRemoteAccountRepository : RemoteAccountRepository {
    suspend fun queryNewUserInfo(): RepositoryResponse<NewUserInfoQueryResponse>

    suspend fun queryUpdatedUserInfo(): RepositoryResponse<UpdatedUserInfoQueryResponse>
}
