using System.Collections.Immutable;
using MessageR.Server.Core;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;

namespace MessageR.Server.Domain.Conversation;

public class ConversationRoot : AggregateRoot<ConversationId>
{
    private ConversationRoot(
        ConversationId id,
        GroupId groupId,
        GroupName? groupName,
        ImmutableArray<GroupMemberId> groupMemberIds,
        ConversationOwnerId ownerId,
        UserAccountId ownerAccountId
    )
        : base(id)
    {
        Group = new Group(groupId, groupMemberIds, groupName);
        OwnerId = ownerId;
        AccountId = ownerAccountId;
    }

    public Group Group { get; private set; }

    public UserAccountId AccountId { get; set; }
    public ConversationOwnerId OwnerId { get; }

    public bool IsTwoPartyConversation => Group is { Name: null, MemberIds.Length: 2 };

    public ImmutableArray<ConversationMessage> NewOrUpdatedMessages { get; set; } = [];

    public ImmutableArray<ConversationMessageId> DiscardMessageIds { get; set; } = [];

    public static ConversationRoot Create(
        UserAccountId ownerAccountId,
        ConversationId id,
        GroupId groupId,
        ConversationOwnerId ownerId,
        GroupName? groupName,
        IEnumerable<GroupMemberId>? groupMemberIds = null
    ) => new(id, groupId, groupName, [.. groupMemberIds ?? []], ownerId, ownerAccountId);

    public static ConversationRoot New(
        UserAccountId ownerAccountId,
        ConversationOwnerId ownerId,
        GroupName? groupName,
        IEnumerable<GroupMemberId> groupMemberIds
    ) =>
        Create(
            ownerAccountId,
            ConversationId.New(),
            GroupId.New(),
            ownerId,
            groupName,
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

    public NewConversationMessage AddNewMessage(
        MessageSenderId senderId,
        MessageText text,
        DateTimeOffset sentAt
    )
    {
        var message = new NewConversationMessage(
            ConversationMessageId.New(),
            senderId,
            text,
            sentAt
        );
        AddMessages(message);

        return message;
    }

    public UpdatedConversationMessage UpdateMessage(
        ConversationMessageId id,
        MessageSenderId senderId,
        MessageText text,
        DateTimeOffset sentAt,
        DateTimeOffset editedAt
    )
    {
        var message = new UpdatedConversationMessage(id, senderId, text, sentAt, editedAt);
        AddMessages(message);

        return message;
    }

    public void AddMessages(params IEnumerable<ConversationMessage> messages)
    {
        NewOrUpdatedMessages = [.. messages];
    }

    public void RemoveMessages(params IEnumerable<ConversationMessageId> messageIds)
    {
        DiscardMessageIds = [.. messageIds];
    }

    private void ValidateMembers(ImmutableArray<GroupMemberId> memberIds)
    {
        if (memberIds.Length < 2)
        {
            throw new InvalidOperationException("Group's must contain at least two members.");
        }

        if (!memberIds.Any(mId => mId.Value == OwnerId.Value))
        {
            throw new InvalidOperationException("The conversation owner must be a group member.");
        }
    }
}
