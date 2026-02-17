using System.Collections.Immutable;

namespace MessageR.Server.Domain.Conversation;

public record Group(GroupId Id, ImmutableArray<GroupMemberId> MemberIds, GroupName? Name = null)
    : IEntity<GroupId>;
