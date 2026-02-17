using Fyxr.Server.Infrastructure.Extensions.Upsert;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Infrastructure.Db;
using Microsoft.EntityFrameworkCore;

namespace MessageR.Server.Infrastructure.Repositories;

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
            .Select(e => new { Messages = e.Messages, MemberAccounts = e.MemberAccounts });
        var collections = await query.SingleOrDefaultAsync();

        var entity = new Conversation
        {
            OwnerAccountId = aggregateRoot.OwnerId.Value,
            Id = aggregateRoot.Id.Value,
            GroupId = aggregateRoot.Group.Id.Value,
            GroupName = aggregateRoot.Group.Name?.Value,
        };

        if (aggregateRoot.DiscardMessageIds is { Length: > 0 } discardMessageIds)
        {
            var idsToDelete = discardMessageIds.Select(m => m.Value);
            var updatedMessages =
                collections?.Messages.Where(m => !idsToDelete.Contains(m.Id)) ?? [];
            entity.Messages = [.. updatedMessages];
        }

        await dbContext.Conversations.AddOrUpdateAsync(
            entity,
            opt =>
                opt.ExcludeFromUpdate(e => new
                {
                    e.Id,
                    e.GroupId,
                    e.OwnerAccountId,
                })
        );

        if (aggregateRoot.NewOrUpdatedMessages is { Length: > 0 } newMessages)
        {
            Message[] messageEntities =
            [
                .. entity.Messages,
                .. newMessages.Select(m => new Message
                {
                    Id = m.Id.Value,
                    ConversationId = aggregateRoot.Id.Value,
                    Text = m.Text.Value,
                    SenderAccountId = m.SenderId.Value,
                    SentAt = m is NewConversationMessage { SentAt: var sa } ? sa : default,
                    EditedAt = m is UpdatedConversationMessage { EditedAt: var ea } ? ea : null,
                }),
            ];

            await dbContext.Messages.BulkAddOrUpdateAsync(
                messageEntities,
                opt =>
                    opt.ExcludeFromAdd(e => new
                        {
                            e.CreatedAt,
                            e.UpdatedAt,
                            e.EditedAt,
                        })
                        .ExcludeFromUpdate(e => new
                        {
                            e.Id,
                            e.CreatedAt,
                            e.UpdatedAt,
                            e.SentAt,
                        })
            );
        }

        var memberIds = aggregateRoot.Group.MemberIds.Select(mId => mId.Value).ToArray();

        await dbContext
            .AccountConversations.Where(e => !memberIds.AsQueryable().Contains(e.AccountResourceId))
            .ExecuteDeleteAsync();

        var accountConversations = memberIds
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
            })
            .ToArray();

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
            Id = e.Id,
            GroupId = e.GroupId,
            GroupName = e.GroupName,
            GroupMemberIds = e.MemberAccounts.AsQueryable().Select(a => a.PublicId).ToList(),
            ConversationOwnerId = e.OwnerAccount!.PublicId,
            ConversationOwnerAccountId = e.OwnerAccountId,
        });

        if (
            await query.SingleOrDefaultAsync()
            is not {
                Id: var id,
                GroupId: var groupId,
                GroupName: var groupName,
                GroupMemberIds: { } groupMemberIds,
                ConversationOwnerId: var conversationOwnerId,
                ConversationOwnerAccountId: var conversationOwnerAccountId
            }
        )
        {
            return null;
        }

        var aggRoot = ConversationRoot.Create(
            UserAccountId.Create(conversationOwnerAccountId),
            ConversationId.Create(id),
            GroupId.Create(groupId),
            ConversationOwnerId.Create(conversationOwnerId),
            groupName is not null ? GroupName.CreateValue(groupName) : null,
            [.. groupMemberIds.Select(mId => GroupMemberId.Create(mId))]
        );

        return aggRoot;
    }
}
