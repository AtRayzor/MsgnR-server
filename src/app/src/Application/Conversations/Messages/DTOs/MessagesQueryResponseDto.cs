using MessageR.Server.Core;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Media.DTOs;

namespace MessengeR.Server.Services.Conversations.Messages.DTOs;

public sealed record MessagesQueryResponseDto(
    MessageId Id,
    IdempotencyId IdempotencyId,
    ConversationId ConversationId,
    MessageText Text,
    MessageSenderId SenderId,
    CommentParentId? ParentId,
    CommentId[] CommentIds,
    DisplayName SenderDisplayName,
    IEnumerable<ImageQueryResponseDto<MessageImageId>> Photos,
    IEnumerable<MessageReactionQueryResponseDto> Reactions,
    DateTimeOffset SentAt,
    DateTimeOffset? EditedAt = null
);
