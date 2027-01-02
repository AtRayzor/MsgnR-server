using System.Collections.Immutable;
using Microsoft.EntityFrameworkCore;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Domain.Shared;
using MsgnR.Server.Infrastructure.Db;
using MsgnR.Server.Infrastructure.Extensions.Upsert;

namespace MsgnR.Server.Infrastructure.Repositories;

public class ConversationRepository(MessageRDbContext dbContext) : IConversationRepository
{
    public async ValueTask<ConversationRoot?> GetAsync(ConversationId id)
    {
        var query = dbContext.Conversations.Where(e => e.Id == id.Value);

        return await GetCoreAsync(query);
    }

    public async ValueTask StoreAsync(ConversationRoot aggregateRoot)
    {
        var query = dbContext
            .Conversations.Where(e => e.Id == aggregateRoot.Id.Value)
            .Select(e => new { e.Messages, e.MemberAccounts });
        var collections = await query.SingleOrDefaultAsync();

        var entity = new Conversation
        {
            Id = aggregateRoot.Id.Value,
            GroupId = aggregateRoot.Group.Id.Value,
            GroupName = aggregateRoot.Group.Name?.Value,
            ResourceCreatedAt = aggregateRoot.SyncTimeStamps.CreatedAt,
            ResourceUpdatedAt = aggregateRoot.SyncTimeStamps.UpdatedAt,
            ResourceDeletedAt = aggregateRoot.SyncTimeStamps.SoftDeletedAt,
            FallbackColor = aggregateRoot.Group.FallbackColor?.Value,
        };

        await dbContext.Conversations.AddOrUpdateAsync(entity, opt =>
            opt.ExcludeFromAdd(e => new
                {
                    e.CreatedAt,
                    e.UpdatedAt,
                    e.DeletedAt,
                    e.ResourceUpdatedAt,
                    e.ResourceDeletedAt,
                })
                .ExcludeFromUpdate(e => new
                {
                    e.Id,
                    e.GroupId,
                    e.CreatedAt,
                    e.UpdatedAt,
                })
        );

        var memberIds = aggregateRoot.Group.MemberIds.Select(mId => mId.Value).ToArray();

        await dbContext
            .AccountConversations.Where(e => !memberIds.AsQueryable().Contains(e.AccountResourceId))
            .ExecuteDeleteAsync();

        AccountConversation[] accountConversations =
        [
            .. memberIds
                .LeftJoin(
                    collections?.MemberAccounts ?? [],
                    id => id,
                    acc => acc.PublicId,
                    Guid? (mId, acc) => acc is null ? mId : null
                )
                .OfType<Guid>()
                .Select(id => new AccountConversation
                {
                    AccountResourceId = id,
                    ConversationId = aggregateRoot.Id.Value,
                }),
            new()
            {
                AccountResourceId = aggregateRoot.OwnerResourceId.Value,
                ConversationId = aggregateRoot.Id.Value,
                ConversationOwnedByAccount = true,
            },
        ];

        if (accountConversations.Length > 0)
        {
            await dbContext.AccountConversations.AddRangeAsync(accountConversations);
            await dbContext.SaveChangesAsync();
        }
    }

    public async ValueTask DeleteAsync(ConversationId id)
    {
        await dbContext.Conversations.Where(e => e.Id == id.Value).ExecuteDeleteAsync();
    }

    public async ValueTask<ConversationRoot?> TryGetTwoPartyConversationAsync(
        GroupMemberId memberId0,
        GroupMemberId memberId1
    )
    {
        var query = dbContext.Conversations.Where(e =>
            e.MemberAccounts.AsQueryable().Count() == 2
            && e.MemberAccounts.AsQueryable().Any(ma => ma.PublicId == memberId0.Value)
            && e.MemberAccounts.AsQueryable().Any(ma => ma.PublicId == memberId1.Value)
        );

        return await GetCoreAsync(query);
    }

    private async ValueTask<ConversationRoot?> GetCoreAsync(IQueryable<Conversation> queryable)
    {
        var query = queryable.Select(e => new
        {
            e.Id,
            e.GroupId,
            e.GroupName,
            GroupMemberIds = e.MemberAccounts.AsQueryable().Select(a => a.PublicId).ToList(),
            InstallationIds = e
                .MemberAccounts.AsQueryable()
                .SelectMany(a => a.RegisteredInstallations),
            ConversationOwnerId = e
                .Memberships.AsQueryable()
                .Where(m => m.ConversationOwnedByAccount)
                .Select(m => m.Account!.Id)
                .Single(),
            ConversationOwnerResourceId = e
                .Memberships.AsQueryable()
                .Where(m => m.ConversationOwnedByAccount)
                .Select(m => m.AccountResourceId)
                .Single(),
            e.FallbackColor,
            MessageIds = e.Messages.AsQueryable().Select(m => m.Id).ToList(),
            e.ResourceCreatedAt,
            e.ResourceUpdatedAt,
            e.ResourceDeletedAt,
        });

        if (
            await query.SingleOrDefaultAsync()
            is not {
                Id: var id,
                GroupId: var groupId,
                GroupName: var groupName,
                GroupMemberIds: { } groupMemberIds,
                InstallationIds: var installations,
                ConversationOwnerId: var conversationOwnerId,
                ConversationOwnerResourceId: var conversationOwnerAccountId,
                MessageIds: var messageIds,
                ResourceCreatedAt: { } resourceCreatedAt,
                ResourceUpdatedAt: var resourceUpdatedAt,
                ResourceDeletedAt: var resourceDeletedAt,
                FallbackColor: { } fallbackColor,
            }
        )
        {
            return null;
        }

        var aggRoot = ConversationRoot.Create(
            AccountResourceId.Create(conversationOwnerAccountId),
            ConversationId.Create(id),
            GroupId.Create(groupId),
            groupName is not null ? GroupName.CreateValue(groupName) : null,
            new SyncTimeStamps(resourceCreatedAt, resourceUpdatedAt, resourceDeletedAt),
            FallbackColor.CreateValue(fallbackColor),
            [.. groupMemberIds.Select(gid => GroupMemberId.Create(gid))],
            [.. messageIds.Select(m => ConversationMessageId.Create(m))],
            [
                .. installations.Select(inst =>
                    AppInstallationClientId.CreateValue(inst.InstallationId)
                ),
            ]
        );

        return aggRoot;
    }

    private async Task UpdateMessageReactionsAsync(ImmutableArray<ConversationMessageBase> messages)
    {
        var messageIds = messages.Select(m => m.Id.Value);
        var updatedReactions = messages
            .SelectMany(m =>
                m.Content.Reactions.Select(r => new Reaction
                {
                    ReactorAccountResourceId = r.ReactorId.Value,
                    MessageId = m.Id.Value,
                    Emoji = r.Symbol.Value,
                })
            )
            .ToArray();

        var currentReactions = await dbContext
            .Messages.Where(e => messageIds.Contains(e.Id))
            .SelectMany(e => e.Reactions)
            .ToArrayAsync();
        var updated = updatedReactions
            .LeftJoin(
                currentReactions,
                ur => (ur.ReactorAccountResourceId, ur.MessageId),
                cr => (cr.ReactorAccountResourceId, cr.MessageId),
                (ur, cr) =>
                {
                    ur.Id = cr?.Id ?? Guid.CreateVersion7();

                    return ur;
                }
            )
            .ToArray();

        await dbContext.Reactions.BulkAddOrUpdateAsync(updated, opt =>
            opt.ExcludeFromAdd(e => new { e.CreatedAt, e.UpdatedAt })
                .ExcludeFromUpdate(e => new
                {
                    e.Id,
                    e.CreatedAt,

                    e.UpdatedAt,
                })
        );

        var toBeRemoved = currentReactions
            .LeftJoin(updated, cr => cr.Id, ur => ur.Id, (cr, ur) => ur is null ? cr : null)
            .OfType<Reaction>();

        dbContext.Reactions.RemoveRange(toBeRemoved);
    }
}
