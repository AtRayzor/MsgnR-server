using System.Collections.Immutable;
using MessageR.Server.Domain.Accounts;

namespace MessageR.Server.Domain.Conversation;

public record Group(
    GroupId Id,
    ImmutableArray<GroupMemberId> MemberIds,
    GroupName? Name = null,
    GroupDisplayImage? DisplayPhoto = null
) : IEntity<GroupId>;
