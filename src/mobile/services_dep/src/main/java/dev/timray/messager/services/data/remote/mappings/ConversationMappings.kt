package dev.timray.messager.services.data.remote.mappings

import dev.timray.messager.data.remote.dtos.conversations.ConversationQueryDto
import dev.timray.messager.data.remote.dtos.conversations.CreateConversationCommandDto
import dev.timray.messager.services.data.remote.contracts.conversations.ConversationQuery
import dev.timray.messager.services.data.remote.contracts.conversations.CreateConversationCommand

fun CreateConversationCommandDto.toCommand() = CreateConversationCommand(payload = this)

fun ConversationQueryDto.toQuery() = ConversationQuery(this)
