package dev.timray.messager.data.remote.mappings

import dev.timray.messager.data.remote.contracts.contacts.AddContactCommand
import dev.timray.messager.data.remote.contracts.contacts.AddContactCommandPayload
import dev.timray.messager.data.remote.contracts.contacts.ContactQueryResponse
import dev.timray.messager.data.remote.contracts.contacts.ContactsBulkQuery
import dev.timray.messager.data.remote.contracts.contacts.ContactsBulkQueryParams
import dev.timray.messager.data.remote.contracts.contacts.ContactsSearchQuery
import dev.timray.messager.data.remote.contracts.contacts.MatchContactsQuery
import dev.timray.messager.data.remote.contracts.contacts.MatchContactsQueryParams
import dev.timray.messager.data.remote.contracts.contacts.UserSearchQueryParams
import dev.timray.messager.services.remote.data.dtos.contacts.AddContactCommandDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactsBulkQueryDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactsSearchQueryDto
import dev.timray.messager.services.remote.data.dtos.contacts.MatchContactsQueryDto

fun ContactQueryResponse.toDTO(): ContactQueryResponseDto =
    ContactQueryResponseDto(
        id = id,
        resourceId = resourceId,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = givenName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
        avatarPhoto = avatarPhoto?.toDTO(),
        fallbackColor = fallbackColor,
    )

fun ContactsSearchQueryDto.toQuery(): ContactsSearchQuery =
    ContactsSearchQuery(
        params =
            UserSearchQueryParams(
                q = q,
                searchTypes = types,
            ),
    )

fun AddContactCommandDto.toCommand(): AddContactCommand =
    AddContactCommand(
        payload =
            AddContactCommandPayload(
                targetId = targetId,
            ),
    )

fun ContactsBulkQueryDto.toQuery(): ContactsBulkQuery =
    ContactsBulkQuery(
        params =
            ContactsBulkQueryParams(
                afterTime = afterTime,
            ),
    )

fun List<MatchContactsQueryDto>.toQuery(): MatchContactsQuery =
    MatchContactsQuery(
        params =
            map { queryDto ->
                queryDto.run {
                    MatchContactsQueryParams(
                        number = number,
                        email = email,
                        displayName = displayName,
                    )
                }
            },
    )
