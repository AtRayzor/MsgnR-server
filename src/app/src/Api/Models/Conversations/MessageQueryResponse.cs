using MsgnR.Server.Api.Models.Media;

namespace MsgnR.Server.Api.Models.Conversations;

public sealed record MessageQueryResponse(
    string Id,
    string IdempotencyId,
    string ConversationId,
    string Text,
    string SenderId,
    string? ParentId,
    IEnumerable<string> CommentIds,
    string SenderName,
    IEnumerable<MessageReactionQueryResponse> Reactions,
    IEnumerable<ImageQueryResponse> Photos,
    long SentAt,
    long? EditedAt
);
