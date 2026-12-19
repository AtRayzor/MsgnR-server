package dev.timray.messager.data.remote.repositories

import dev.timray.messager.data.remote.clients.AddressBookEndpointsApi
import dev.timray.messager.data.remote.mappings.mapToRepositoryResponse
import dev.timray.messager.data.remote.mappings.toCommand
import dev.timray.messager.data.remote.mappings.toDTO
import dev.timray.messager.data.remote.mappings.toQuery
import dev.timray.messager.data.remote.mappings.toRepositoryResponse
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.remote.data.dtos.contacts.AddContactCommandDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactsBulkQueryDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactsSearchQueryDto
import dev.timray.messager.services.remote.data.dtos.contacts.MatchContactsQueryDto
import dev.timray.messager.services.remote.data.repositories.RemoteAddressBookRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Inject
@ContributesBinding(AppScope::class, binding = binding<RemoteAddressBookRepository>())
class RemoteAddressBookRepositoryImpl(
    private val endpointsApi: AddressBookEndpointsApi,
    @IOCoroutineDispatcher private val ioCoroutineDispatcher: CoroutineDispatcher,
) : RemoteAddressBookRepository {
    override suspend fun contactsBulkQuery(
        dto: ContactsBulkQueryDto,
    ): RepositoryResponse<List<ContactQueryResponseDto>> =
        withContext(ioCoroutineDispatcher) {
            mapExceptions {
                endpointsApi.bulkQueryContacts(dto.toQuery()).mapToRepositoryResponse { responses ->
                    responses.map { resp -> resp.toDTO() }
                }
            }
        }

    override suspend fun addContact(dto: AddContactCommandDto): RepositoryResponse<Unit> =
        withContext(ioCoroutineDispatcher) {
            mapExceptions {
                endpointsApi.addContact(dto.toCommand()).toRepositoryResponse()
            }
        }

    override suspend fun matchContacts(
        dtos: List<MatchContactsQueryDto>,
    ): RepositoryResponse<List<ContactQueryResponseDto>> =
        withContext(ioCoroutineDispatcher) {
            mapExceptions {
                endpointsApi.matchContactsQuery(dtos.toQuery()).mapToRepositoryResponse { results ->
                    results.map { res -> res.toDTO() }
                }
            }
        }

    override suspend fun searchUsers(
        dto: ContactsSearchQueryDto,
    ): RepositoryResponse<List<ContactQueryResponseDto>> =
        withContext(ioCoroutineDispatcher) {
            mapExceptions {
                endpointsApi.contactSearch(dto.toQuery()).mapToRepositoryResponse { responses ->
                    responses.map { resp -> resp.toDTO() }
                }
            }
        }
}
