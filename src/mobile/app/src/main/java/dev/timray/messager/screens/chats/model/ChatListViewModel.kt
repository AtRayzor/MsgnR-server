package dev.timray.messager.screens.chats.model

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.model.IntentHandlerViewModelBase
import dev.timray.messager.screens.chats.components.ChatListItemContent
import dev.timray.messager.services.account.RemoteUserIds
import dev.timray.messager.services.account.UserIdsProvider
import dev.timray.messager.services.local.data.dtos.LocalConversationQueryDto
import dev.timray.messager.services.local.data.repositories.LocalConversationRepository
import dev.timray.messager.utils.createTickFlow
import dev.timray.messager.utils.formatDisplayTimeOffset
import dev.timray.messager.utils.utils.dedupeBy
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

@ViewModelKey
@SingleIn(ViewModelScope::class)
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
class ChatListViewModel(
    userIdsProvider: UserIdsProvider,
    localRepository: LocalConversationRepository,
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
) : IntentHandlerViewModelBase<ChatListState, ChatListIntent>(viewModelScope) {
    override val state: StateFlow<ChatListState> by lazy {
        combineTransform(
            userIdsProvider.remoteFlow.filterIsInstance<RemoteUserIds.Content>(),
            localRepository.queryRecentConversationsAsFlow(),
            createTickFlow(30.seconds),
        ) { remoteIds, dtoList, now ->
            emit(
                ChatListState(
                    chatList = dtoList.createItemContent(remoteIds.resourceId, now),
                ),
            )
        }.catch { cause ->
            Log.e(
                "Chat-list",
                "An unexpected error occurred while trying to create the chat list.",
                cause,
            )
        }.stateIn(
            viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = ChatListState(),
        )
    }

    override fun handle(intent: ChatListIntent) {
        when (intent) {
            is ChatListIntent.OpenChat -> TODO()
        }
    }

    private companion object {
        val tickInterval: Duration = 1.minutes
    }
}

internal fun LocalConversationQueryDto.createGroupDisplayName(resourceId: String): String =
    when {
        group.name != null -> {
            group.name!!
        }

        members.size == 2 -> {
            members.single { member -> member.memberId != resourceId }.displayName
                ?: error("The other chat participant does not have a display name.")
        }

        else -> {
            error(
                "Either the chat group needs to have a name or the chat needs to have two participants.",
            )
        }
    }

private fun List<LocalConversationQueryDto>.createItemContent(
    resourceId: String,
    now: Instant,
): List<ChatListItemContent> =
    dedupeBy { dto -> dto.id }
        .map { dto ->
            ChatListItemContent(
                id = dto.id,
                displayName = dto.createGroupDisplayName(resourceId),
                latestMessageText = dto.latestMessage?.text,
                latestMessageTime =
                    dto.latestMessage?.sentAt?.let { sentAt ->
                        formatDisplayTimeOffset(sentAt, now)
                    },
                avatarSource =
                    dto.group.displayPhoto?.let { displayPhoto ->
                        PhotoInfo(
                            src = displayPhoto.url,
                            altText = displayPhoto.altText,
                        )
                    },
                fallbackColor = dto.group.groupFallbackColor,
            )
        }
