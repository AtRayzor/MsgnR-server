using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Messages;
using MsgnR.Server.Services.Media.DTOs;

namespace MsgnR.Server.Services.Conversations.Messages.DTOs;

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
