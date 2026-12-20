using System.Linq.Expressions;
using LinqKit;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;
using MessageR.Server.Infrastructure.Db;
using Microsoft.EntityFrameworkCore;

namespace MessageR.Server.Infrastructure.Repositories;

public class AddressBookRepository(MessageRDbContext dbContext) : IAddressBookRepository
{
    public async Task<AddressBookRoot?> GetByAccountId(UserAccountId id) =>
        await GetCoreAsync(e => e.Id == id.Value);

    public async ValueTask<AddressBookRoot?> GetAsync(AddressBookId id) =>
        await GetCoreAsync(e => e.AddressBookId == id.Value);

    private async ValueTask<AddressBookRoot?> GetCoreAsync(Expression<Func<Account, bool>> filter)
    {
        var query = dbContext
            .Accounts.Where(filter)
            .Select(e => new
            {
                AddressBookId = e.AddressBookId,
                OwnerAccountId = e.Id,
                OwnerResourceId = e.PublicId,
                ContactIds = e
                    .AccountRelationships.AsQueryable()
                    .Where(ar => ar.AccountId == e.Id && ar.Kind == AccountRelationshipKind.Contact)
                    .Select(ar => ContactId.Create(ar.TargetAccount!.Id))
                    .AsEnumerable(),
                BlockedAccountIds = e
                    .AccountRelationships.AsQueryable()
                    .Where(ar => ar.AccountId == e.Id && ar.Kind == AccountRelationshipKind.Block)
                    .Select(ar => BlockedAccountId.Create(ar.TargetAccount!.Id))
                    .AsEnumerable(),
            });

        if (
            await query.SingleOrDefaultAsync()
            is not {
                AddressBookId: var addressBookId,
                OwnerAccountId: var ownerAccountId,
                OwnerResourceId: var resourceId,
                ContactIds: var contactIds,
                BlockedAccountIds: var blockedAccountIds
            }
        )
        {
            return null;
        }

        return AddressBookRoot.Create(
            id: AddressBookId.Create(addressBookId),
            ownerAccountId: UserAccountId.Create(ownerAccountId),
            ownerResourceId: AccountResourceId.Create(resourceId),
            contactIds,
            blockedAccountIds
        );
    }

    public async ValueTask StoreAsync(AddressBookRoot aggregateRoot)
    {
        aggregateRoot.NormalizeAndAndRemove();

        var contactsPredicate = BuildExpression(
            aggregateRoot.Id,
            [.. aggregateRoot.ContactIds.ToBeRemoved],
            AccountRelationshipKind.Contact
        );
        var blockedPredicate = BuildExpression(
            aggregateRoot.Id,
            [.. aggregateRoot.BlockedAccountIds.ToBeRemoved],
            AccountRelationshipKind.Block
        );

        await dbContext.AccountRelationships.Where(contactsPredicate).ExecuteDeleteAsync();
        await dbContext.AccountRelationships.Where(blockedPredicate).ExecuteDeleteAsync();

        var builder = PredicateBuilder.New<Account>(false);

        foreach (var contactId in aggregateRoot.ContactIds.ToBeAdded)
        {
            builder.Or(e => e.PublicId == contactId.Value);
        }

        var accountsToAdd = await dbContext.Accounts.Where(builder).ToArrayAsync();

        var contactsToAdd = accountsToAdd.Select(a => new AccountRelationship
        {
            AddressBookId = aggregateRoot.Id.Value,
            AccountId = aggregateRoot.OwnerAccountId.Value,
            TargetAccountId = a.Id,
            Kind = AccountRelationshipKind.Contact,
        });

        var contactsToBlock = aggregateRoot.BlockedAccountIds.ToBeAdded.Select(
            b => new AccountRelationship
            {
                AddressBookId = aggregateRoot.Id.Value,
                AccountId = aggregateRoot.OwnerResourceId.Value,
                TargetAccountId = b.Value,
                Kind = AccountRelationshipKind.Block,
            }
        );

        await dbContext.AccountRelationships.AddRangeAsync([.. contactsToBlock, .. contactsToAdd]);
        await dbContext.SaveChangesAsync();
    }

    public ValueTask DeleteAsync(AddressBookId id)
    {
        throw new NotImplementedException();
    }

    private Expression<Func<AccountRelationship, bool>> BuildExpression(
        AddressBookId addressBookId,
        IEnumerable<ITypeSafeId<Guid>> ids,
        AccountRelationshipKind kind
    )
    {
        var builder = PredicateBuilder.New<AccountRelationship>(e =>
            e.Kind == kind && e.Id == addressBookId.Value
        );
        var orBuilder = PredicateBuilder.New<AccountRelationship>(false);

        foreach (var id in ids)
        {
            orBuilder.Or(e => e.TargetAccountId == id.Value);
        }

        return builder.And(orBuilder);
    }
}
