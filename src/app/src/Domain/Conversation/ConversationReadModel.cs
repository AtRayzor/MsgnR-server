using MsgnR.Server.Domain.Abstractions;

namespace MsgnR.Server.Domain.Conversation;

public sealed record ConversationReadModel(
    ConversationId Id,
    GroupId GroupId,
    ConversationOwnerId OwnerId,
    GroupName? GroupName,
    IEnumerable<GroupMemberId> GroupMemberIds,
    int MessageCount,
    DateTimeOffset ResourceCreatedAt,
    DateTimeOffset? ResourceUpdatedAt,
    DateTimeOffset? ResourceDeletedAt
) : IReadModel<ConversationId>, ISyncReadModel;
