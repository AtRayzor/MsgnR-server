using MsgnR.Server.Core.Ids;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Domain.AddressBook;

public class AddressBookRoot : AggregateRoot<AddressBookId>
{
    public bool IsNew { get; }
    public UserAccountId OwnerAccountId { get; }
    public AccountResourceId OwnerResourceId { get; }
    public UpdatableArray<ContactId> ContactIds { get; private set; }

    public UpdatableArray<BlockedAccountId> BlockedAccountIds { get; private set; }

    private AddressBookRoot(
        AddressBookId id,
        UserAccountId ownerAccountId,
        AccountResourceId ownerResourceId,
        IEnumerable<ContactId> contactIds,
        IEnumerable<BlockedAccountId> blockedAccountIds,
        bool isNew
    )
        : base(id)
    {
        OwnerAccountId = ownerAccountId;
        OwnerResourceId = ownerResourceId;
        ContactIds = [.. contactIds];
        BlockedAccountIds = [.. blockedAccountIds];
        IsNew = isNew;
    }

    public static AddressBookRoot Create(
        AddressBookId id,
        UserAccountId ownerAccountId,
        AccountResourceId ownerResourceId,
        IEnumerable<ContactId> contactIds,
        IEnumerable<BlockedAccountId> blockedAccountIds
    ) => new(id, ownerAccountId, ownerResourceId, contactIds, blockedAccountIds, id.IsEmpty);

    public void AddContact(ContactId contactId) => ContactIds = ContactIds.AddNew(contactId);

    public void RemoveContact(ContactId contactId) => ContactIds = ContactIds.Remove(contactId);

    public void BlockAccount(BlockedAccountId blockedAccountId) =>
        BlockedAccountIds = BlockedAccountIds.AddNew(blockedAccountId);

    public void UnblockAccount(BlockedAccountId blockedAccountId) =>
        BlockedAccountIds = BlockedAccountIds.Remove(blockedAccountId);

    public void NormalizeAndAndRemove()
    {
        var updatedContactIds = ContactIds.Update();
        var updatedBlockAccountIds = BlockedAccountIds.Update();
        (ContactId, BlockedAccountId)[] matches = [];

        do
        {
            if (matches.Length > 0)
            {
                var removeContacts = updatedContactIds.ToBeRemoved.AddRange(
                    matches.Select(t => t.Item1)
                );
                ContactIds = ContactIds.ReplaceToBeRemoved(removeContacts);
                var addBlocked = updatedBlockAccountIds.ToBeAdded.AddRange(
                    matches.Select(t => t.Item2)
                );
                BlockedAccountIds = BlockedAccountIds.ReplaceToBeAdded(addBlocked);
            }

            matches = updatedContactIds
                .Join(updatedBlockAccountIds, c => c.Value, b => b.Value, (c, b) => (c, b))
                .ToArray();
        } while (matches.Length > 0);
    }

    AddressBookRoot Clone(AddressBookId id) =>
        Create(id, OwnerAccountId, OwnerResourceId, ContactIds, BlockedAccountIds);
}
