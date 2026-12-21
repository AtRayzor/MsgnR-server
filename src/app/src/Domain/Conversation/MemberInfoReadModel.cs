using MsgnR.Server.Core.Values;

namespace MsgnR.Server.Domain.Conversation;

public sealed record MemberInfoReadModel(
    GroupMemberId MemberId,
    DisplayName DisplayName,
    GroupMemberAvatarReadModel? AvatarPhoto
);
