package dev.timray.messager.screens.chats.model

import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import androidx.lifecycle.viewModelScope
import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.core.chats.Message
import dev.timray.messager.core.chats.MessageReactionGroup
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.model.IntentHandlerViewModelBase
import dev.timray.messager.services.account.UserIdsProvider
import dev.timray.messager.services.account.getResourceId
import dev.timray.messager.services.local.data.dtos.LocalActiveConversationQueryDto
import dev.timray.messager.services.local.data.dtos.LocalCreateMessageCommandDto
import dev.timray.messager.services.local.data.dtos.LocalImageQueryDto
import dev.timray.messager.services.local.data.dtos.LocalMessageQueryDto
import dev.timray.messager.services.local.data.dtos.LocalMessageReactionDto
import dev.timray.messager.services.local.data.repositories.LocalConversationRepository
import dev.timray.messager.services.local.data.repositories.LocalMessageRepository
import dev.timray.messager.services.state.AppStateProvider
import dev.timray.messager.services.state.withFullyAuthorizedUserInfo
import dev.timray.messager.utils.combineCollect
import dev.timray.messager.utils.dateFormatter
import dev.timray.messager.utils.displayDayMonthFormatter
import dev.timray.messager.utils.displayTimeFormater
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.format

@AssistedInject
class ActiveChatViewModel(
    private val repository: LocalConversationRepository,
    private val messageRepository: LocalMessageRepository,
    @Assisted private val id: String,
    @DefaultCoroutineDispatcher private val defaultDispatcher: CoroutineDispatcher,
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    private val idsProvider: UserIdsProvider,
    private val appStateProvider: AppStateProvider,
) : IntentHandlerViewModelBase<ActiveChatState, ActiveChatIntent>(viewModelScope) {
    override val state: StateFlow<ActiveChatState> =
        combineTransform(
            repository.queryAsFlow(id),
            messageRepository.queryChatMessagesAsFlow(id),
        ) { conversation, messages ->
            messages
                .createMap()
                .also { map ->
                    ActiveChatState
                        .Loaded(
                            chatName = conversation.getChatName(idsProvider.getResourceId()),
                            messageMap = map,
                            messageGroups = map.values.toList().groupMessages(),
                            avatarFallbackColor =
                                conversation.group.fallbackColor.let { hex ->
                                    Color(hex.toColorInt())
                                },
                        ).also { state -> emit(state) }
                }
        }.distinctUntilChanged()
            .flowOn(defaultDispatcher)
            .stateIn(
                viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = ActiveChatState.Loading,
            )

    val inputState: StateFlow<InputMessageState>
        field = MutableStateFlow(InputMessageState())

    override fun handle(intent: ActiveChatIntent) {
        when (intent) {
            ActiveChatIntent.SendMessage -> {
                viewModelScope.launch { sendMessage(inputState.value.messageText) }
            }

            is ActiveChatIntent.UpdateMessageInput -> {
                inputState.update { current ->
                    current.copy(messageText = intent.text)
                }
            }
        }
    }

    private suspend fun sendMessage(text: String) {
        appStateProvider.state.withFullyAuthorizedUserInfo { userInfo ->
            LocalCreateMessageCommandDto(
                conversationId = id,
                text = text,
                senderId = userInfo.resourceId,
                senderName = userInfo.displayName,
                parentId = null,
                sentByUser = true,
            ).also { dto ->
                messageRepository.sendMessage(dto)
                clearInputField()
            }
        }
    }

    private fun clearInputField() {
        inputState.update { current -> current.copy(messageText = "", messageTextError = null) }
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(
        ViewModelScope::class,
        binding = binding<ManualViewModelAssistedFactory>(),
    )
    interface Factory : ManualViewModelAssistedFactory {
        fun create(id: String): ActiveChatViewModel
    }
}

private fun List<Message>.groupMessages(): List<MessageGroup> =
    groupBy { message -> message.sentAtDate }
        .map { entry ->
            MessageGroup(
                date = entry.key.format(dateFormatter),
                messageIds = entry.value.map { msg -> msg.id }.toSet(),
            )
        }

private fun LocalMessageQueryDto.toMessage(): Message =
    Message(
        id = id,
        text = text,
        senderId = senderId,
        senderName = senderName,
        photos = photos.toPhotoInfo(),
        sentAtTime = sentAt.format(displayTimeFormater),
        sentAtDate = sentAt.date.format(displayDayMonthFormatter),
        editAtTime = editedAt?.format(displayTimeFormater),
        parentMessageId = parentId,
        reactions = reactions.mapAndGroupReactions(),
    )

private fun List<LocalMessageQueryDto>.createMap(): Map<String, Message> =
    toMessages().associateBy { msg -> msg.id }

private fun List<LocalMessageQueryDto>.toMessages(): List<Message> = map { msg -> msg.toMessage() }

private fun List<LocalMessageReactionDto>.mapAndGroupReactions(): List<MessageReactionGroup> =
    groupBy { reaction -> reaction.symbol }
        .map { entry ->
            MessageReactionGroup(
                symbol = entry.key,
                count = entry.value.size,
                reactorNames =
                    entry.value.map { reaction ->
                        reaction.reactorId
                    },
            )
        }

private fun LocalImageQueryDto.toPhotoInfo(): PhotoInfo =
    PhotoInfo(
        src = url,
        altText = altText,
    )

private fun List<LocalImageQueryDto>.toPhotoInfo(): List<PhotoInfo> =
    map { image -> image.toPhotoInfo() }

private fun LocalActiveConversationQueryDto.getChatName(resourceId: String): String =
    when {
        group.name != null -> {
            group.name!!
        }

        group.members.size == 2 -> {
            group.members.single { member -> member.memberId != resourceId }.displayName
                ?: error("The other chat participant does not have a display name.")
        }

        else -> {
            error(
                "Either the chat group needs to have a name or the chat needs to have two participants.",
            )
        }
    }
