using System.Collections.Immutable;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Domain.Shared;

namespace MsgnR.Server.Domain.Conversation;

public sealed class ConversationRoot : AggregateRoot<ConversationId>
{
    private ConversationRoot(
        ConversationId id,
        GroupId groupId,
        GroupName? groupName,
        ImmutableArray<GroupMemberId> groupMemberIds,
        AccountResourceId ownerResourceId,
        SyncTimeStamps syncTimeStamps
    )
        : base(id)
    {
        Group = new Group(groupId, groupMemberIds, groupName);
        OwnerResourceId = ownerResourceId;
        SyncTimeStamps = syncTimeStamps;
    }

    public Group Group { get; private set; }
    public AccountResourceId OwnerResourceId { get; }
    public AppInstallationClientId[] InstallationIds { get; private set; } = [];

    public ConversationMessageId[] MessageIds { get; private init; } = [];

    public FallbackColor FallbackColor { get; private init; }

    public ConversationType Type =>
        Group switch
        {
            { Name: null, MemberIds.Length: 2 } => ConversationType.Pair,
            { Name: not null } => ConversationType.Group,
            _ => throw new InvalidOperationException(
                "Chat groups are either required to have two members or a display name."
            ),
        };

    public bool IsTwoPartyConversation => Group is { Name: null, MemberIds.Length: 2 };

    public SyncTimeStamps SyncTimeStamps { get; private set; }

    public static ConversationRoot Create(
        AccountResourceId ownerResourceId,
        ConversationId id,
        GroupId groupId,
        GroupName? groupName,
        SyncTimeStamps syncTimeStamps,
        FallbackColor fallbackColor,
        IEnumerable<GroupMemberId>? groupMemberIds = null,
        IEnumerable<ConversationMessageId>? messageIds = null,
        IEnumerable<AppInstallationClientId>? installationIds = null
    ) =>
        new(id, groupId, groupName, [.. groupMemberIds ?? []], ownerResourceId, syncTimeStamps)
        {
            InstallationIds = [.. installationIds ?? []],
            MessageIds = [.. messageIds ?? []],
            FallbackColor = fallbackColor,
        };

    public static ConversationRoot New(
        AccountResourceId ownerResourceId,
        ConversationId conversationId,
        GroupId groupId,
        DateTimeOffset createdAt,
        GroupName? groupName,
        IEnumerable<GroupMemberId> groupMemberIds
    ) =>
        Create(
            ownerResourceId,
            conversationId,
            groupId,
            groupName,
            new SyncTimeStamps(createdAt),
            groupId.GenerateFallbackColor(),
            groupMemberIds
        );

    public void AddMembers(params IEnumerable<GroupMemberId> memberIds)
    {
        var updatedMemberIds = Group.MemberIds.AddRange(memberIds);
        ValidateMembers(updatedMemberIds);

        Group = Group with { MemberIds = [.. updatedMemberIds.Distinct()] };
    }

    public void AddMembers(params IEnumerable<Guid> memberIds) =>
        AddMembers(memberIds.Select(id => GroupMemberId.Create(id)));

    public void RemoveMember(GroupMemberId memberId)
    {
        var updatedMemberIds = Group.MemberIds.Remove(memberId);
        ValidateMembers(updatedMemberIds);
        Group = Group with { MemberIds = updatedMemberIds };
    }

    public void RemoveMember(Guid memberId) => RemoveMember(GroupMemberId.Create(memberId));

    private void ValidateMembers(ImmutableArray<GroupMemberId> memberIds)
    {
        if (memberIds.Length < 2)
        {
            throw new InvalidOperationException("Group's must contain at least two members.");
        }

        if (!memberIds.Any(mId => mId.Value == OwnerResourceId.Value))
        {
            throw new InvalidOperationException("The conversation owner must be a group member.");
        }
    }
}
