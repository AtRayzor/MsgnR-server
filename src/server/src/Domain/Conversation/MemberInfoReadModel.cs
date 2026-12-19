using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Conversation;

public sealed record MemberInfoReadModel(
    GroupMemberId MemberId,
    DisplayName DisplayName,
    GroupMemberAvatarReadModel? AvatarPhoto
);