using MessageR.Server.Domain.Conversation;

namespace MessengeR.Server.Services.Conversations.Messages.DTOs;

public readonly record struct ReactionsCommandResponseDto(
    GroupId GroupId,
    IEnumerable<GroupMemberId> MemberIds
);
