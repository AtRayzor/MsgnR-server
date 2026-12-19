package dev.timray.messager.services.data.remote.mappings

import dev.timray.messager.data.remote.dtos.contacts.AddContactCommandDto
import dev.timray.messager.data.remote.dtos.contacts.BlockUserCommandDto
import dev.timray.messager.data.remote.dtos.contacts.ContactQueryDto
import dev.timray.messager.data.remote.dtos.contacts.ContactsSearchQueryDto
import dev.timray.messager.data.remote.dtos.contacts.RemoveContactCommandDto
import dev.timray.messager.data.remote.dtos.contacts.UnblockUserCommandDto
import dev.timray.messager.services.data.remote.contracts.contacts.AddContactCommand
import dev.timray.messager.services.data.remote.contracts.contacts.BlockUserCommand
import dev.timray.messager.services.data.remote.contracts.contacts.ContactQuery
import dev.timray.messager.services.data.remote.contracts.contacts.ContactsSearchQuery
import dev.timray.messager.services.data.remote.contracts.contacts.RemoveContactCommand
import dev.timray.messager.services.data.remote.contracts.contacts.UnblockUserCommand

fun AddContactCommandDto.toCommand() = AddContactCommand(this)

fun RemoveContactCommandDto.toCommand() = RemoveContactCommand(this)

fun ContactQueryDto.toQuery() = ContactQuery(this)

fun ContactsSearchQueryDto.toQuery() = ContactsSearchQuery(this)

fun BlockUserCommandDto.toCommand() = BlockUserCommand(this)

fun UnblockUserCommandDto.toCommand() = UnblockUserCommand(this)
