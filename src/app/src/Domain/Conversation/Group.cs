using System.Collections.Immutable;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Domain.Conversation;

public record Group(
    GroupId Id,
    ImmutableArray<GroupMemberId> MemberIds,
    GroupName? Name = null,
    GroupDisplayImage? DisplayPhoto = null,
    FallbackColor? FallbackColor = null
) : IEntity<GroupId>;
