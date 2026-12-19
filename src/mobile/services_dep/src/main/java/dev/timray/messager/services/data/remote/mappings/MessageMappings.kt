package dev.timray.messager.services.data.remote.mappings

import dev.timray.messager.data.remote.dtos.messages.AddMessageReactionCommandDto
import dev.timray.messager.data.remote.dtos.messages.MessageQueryDto
import dev.timray.messager.data.remote.dtos.messages.RemoveMessageReactionCommandDto
import dev.timray.messager.data.remote.dtos.messages.SendMessageRequestDto
import dev.timray.messager.services.data.remote.contracts.messages.AddMessageReactionCommand
import dev.timray.messager.services.data.remote.contracts.messages.AddMessageReactionCommandParams
import dev.timray.messager.services.data.remote.contracts.messages.AddMessageReactionCommandPayload
import dev.timray.messager.services.data.remote.contracts.messages.MessageQuery
import dev.timray.messager.services.data.remote.contracts.messages.RemoveMessageReactionCommand
import dev.timray.messager.services.data.remote.contracts.messages.SendMessageRequest
import dev.timray.messager.services.data.remote.contracts.messages.SendMessageRequestParams
import dev.timray.messager.services.data.remote.contracts.messages.SendMessageRequestPayload

fun SendMessageRequestDto.toRequest(): SendMessageRequest {
    val params: SendMessageRequestParams =
        when (this) {
            is SendMessageRequestDto.Edited -> {
                SendMessageRequestParams.Edited(
                    id = id,
                    conversationId = conversationId,
                    senderId = senderId,
                    editedAt = editedAt,
                )
            }

            is SendMessageRequestDto.InNewConversation -> {
                SendMessageRequestParams.InNewConversation(
                    idempotencyId = idempotencyId,
                    senderId = senderId,
                    targetId = targetId,
                    sentAt = sentAt,
                    parentId = parentId,
                )
            }

            is SendMessageRequestDto.New -> {
                SendMessageRequestParams.New(
                    idempotencyId = idempotencyId,
                    conversationId = conversationId,
                    senderId = senderId,
                    sentAt = sentAt,
                    parentId = parentId,
                )
            }
        }

    val payload = SendMessageRequestPayload(text)

    return SendMessageRequest(params = params, payload = payload)
}

fun MessageQueryDto.toQuery() = MessageQuery(this)

fun AddMessageReactionCommandDto.toCommand() =
    AddMessageReactionCommand(
        params =
            AddMessageReactionCommandParams(
                conversationId = conversationId,
                messageId = messageId,
            ),
        payload = AddMessageReactionCommandPayload(symbol = symbol, reactorId = reactorId),
    )

fun RemoveMessageReactionCommandDto.toCommand() = RemoveMessageReactionCommand(this)
