package dev.timray.messager.services.mappers

import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.core.chats.DateMessagesGroup
import dev.timray.messager.core.chats.Message
import dev.timray.messager.core.chats.MessageReactionGroup
import dev.timray.messager.data.remote.dtos.messages.MessageReactionQueryResponseDto
import dev.timray.messager.services.data.local.dtos.LocalMessageQueryDto

/*fun List<Message>.toDateGroups() =
    groupBy { it.sentAtDate }
        .map { DateMessagesGroup(date = it.key, messages = it.value) }

fun List<LocalMessageQueryDto>.toDisplayModel(): List<Message> {
    val parentMap = filter { it.parentId != null }.associate { it.id to it.parentId!! }

    val mapped =
        map { dto ->
            Message(
                id = dto.id,
                text = dto.text,
                senderId = dto.senderId,
                senderName = dto.senderName,
                photos =
                    dto.photos.map { photo ->
                        PhotoInfo(
                            src = photo.url,
                            altText = photo.altText ?: "",
                        )
                    },
                reactions = dto.reactions.group(),
                parentMessage = null,
                editAtTime = dto.editedAt,
                sentAtTime = dto.sentAt,
                sentAtDate = dto.sentAt,
            )
        }

    val idMap = mapped.associateBy { it.id }

    return mapped.map {
        val parentId = parentMap[it.id] ?: return@map it
        val parentModel = idMap[parentId] ?: return@map it
        it.copy(parentMessage = parentModel)
    }
}

fun List<MessageReactionQueryResponseDto>.group(): List<MessageReactionGroup> =
    groupBy { it.symbol }.map { pair ->
        MessageReactionGroup(symbol = pair.key, count = pair.value.size)
    }*/
