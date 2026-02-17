using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;

namespace MessageR.Server.Domain.UserConversations;

public sealed record UserConversationReadModel(
    UserConversationId Id,
    GroupId GroupId,
    GroupName? GroupName,
    List<UserConversationReadModel.LatestMessageModel> LatestMessageCollection
) : IReadModel<UserConversationId>
{
    public sealed record LatestMessageModel(
        ConversationMessageId Id,
        MessageText Text,
        MessageSenderId SenderId,
        DisplayName SenderName,
        DateTimeOffset SentAt,
        DateTimeOffset? EditedAt
    );
}
