using MsgnR.Server.Domain.Conversation;

namespace MsgnR.Server.Services.Conversations.Messages.DTOs;

public readonly record struct ReactionsCommandResponseDto(
    GroupId GroupId,
    IEnumerable<GroupMemberId> MemberIds
);
