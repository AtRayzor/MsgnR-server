using System.Linq.Expressions;
using Fyxr.Server.Infrastructure.Extensions.Upsert;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessageR.Server.Infrastructure.Db;
using MessageR.Server.Infrastructure.Extensions.Upsert;
using Microsoft.EntityFrameworkCore;

namespace MessageR.Server.Infrastructure.Repositories;

public class MessageRepository(MessageRDbContext dbContext) : IMessageRepository
{
    public ValueTask<MessageRoot?> GetAsync(MessageId id)
    {
        throw new NotImplementedException();
    }

    public async ValueTask StoreAsync(MessageRoot aggregateRoot)
    {
        var entity = PopulateEntity(aggregateRoot);
        var reactions =
            aggregateRoot.Content.Reactions.Select(r =>
                PopulateReaction(r, aggregateRoot.Id)
            );
        var reactionsToRemoveIds =
            aggregateRoot
                .RemovedReactionIds
                .Select(r => r.Value)
                .ToArray();

        await dbContext.Messages.AddOrUpdateAsync(entity, MessageOptions);


        await dbContext.Reactions.BulkAddOrUpdateAsync(
            reactions,
            ReactionOptions
        );


        if (reactionsToRemoveIds is not [])
        {
            await dbContext
                .Reactions
                .Where(e => reactionsToRemoveIds.AsQueryable().Contains(e.Id))
                .ExecuteDeleteAsync();
        }
    }

    public async ValueTask DeleteAsync(MessageId id)
    {
        await dbContext
            .Messages
            .Where(e => e.Id == id.Value)
            .ExecuteDeleteAsync();
    }

    public async ValueTask<IEnumerable<MessageRoot>> GetAllAsync() =>
        await dbContext.Messages.Select(Projection).ToArrayAsync();

    public async ValueTask<IEnumerable<MessageRoot>> GetAllAsync(
        IEnumerable<MessageId> ids
    ) => await dbContext
        .Messages
        .Where(e => ids.AsQueryable().Any(r => r.Value == e.Id))
        .Select(Projection)
        .ToArrayAsync();

    public async ValueTask<IEnumerable<MessageRoot>> GetAfter(
        DateTimeOffset afterTime
    ) => await dbContext
        .Messages
        .Where(e =>
            e.ResourceCreatedAt > afterTime
            || e.ResourceUpdatedAt > afterTime
            || e.ResourceDeletedAt > afterTime
        )
        .Select(Projection)
        .ToArrayAsync();

    public async ValueTask StoreAllAsync(IEnumerable<MessageRoot> roots)
    {
        var rootArray = roots.ToArray();
        var entities = rootArray.Select(PopulateEntity);
        var reactions = rootArray.SelectMany(m =>
            m.Content.Reactions.Select(r => PopulateReaction(r, m.Id))
        );
        var reactionsToRemove =
            rootArray
                .SelectMany(m => m.RemovedReactionIds.Select(r => r.Value))
                .ToArray();

        await dbContext.Messages.BulkAddOrUpdateAsync(
            entities,
            MessageOptions
        );

        await dbContext.Reactions.BulkAddOrUpdateAsync(
            reactions,
            ReactionOptions
        );

        if (reactionsToRemove is not [])
        {
            await dbContext
                .Reactions
                .Where(e => reactionsToRemove.AsQueryable().Contains(e.Id))
                .ExecuteDeleteAsync();
        }
    }

    public async ValueTask DeleteAll(IEnumerable<MessageId> ids)
    {
        await dbContext
            .Messages
            .Where(e => ids.AsQueryable().Any(i => i.Value == e.Id))
            .ExecuteDeleteAsync();
    }

    public async ValueTask<IEnumerable<MessageRoot>> GetAllByConversationId(
        ConversationId conversationId
    ) => await dbContext
        .Messages
        .Where(e =>
            e.ConversationId == conversationId.Value
        )
        .Select(Projection)
        .ToArrayAsync();

    private sealed record ReactionModel(
        MessageReactionId Id,
        MessageId MessageId,
        ReactionSymbol Symbol,
        ReactorId ReactorId
    );

    private sealed record ReadModel(
        MessageId Id,
        ConversationId ConversationId,
        IdempotencyId IdempotencyId,
        MessageSenderId SenderId,
        MessageText Text,
        DateTimeOffset SentAt,
        DateTimeOffset? EditedAt,
        CommentParentId? ParentId,
        CommentId[] CommentIds,
        ReactionModel[] Reactions
    );

    private static Expression<Func<Message, MessageRoot>> Projection =>
        field ??= e =>
            MessageRoot.Create(
                e.Id,
                e.ConversationId,
                e.IdempotencyId,
                e.SenderAccount!.PublicId,
                e.Text,
                e.SentAt,
                e.ResourceCreatedAt,
                e.EditedAt,
                e.ParentId,
                e.Comments.AsQueryable().Select(c => c.Id).ToArray(),
                e
                    .Reactions
                    .AsQueryable()
                    .Select(r => MessageReaction.Create(
                            r.Id,
                            r.Emoji,
                            r.ReactorAccountResourceId
                        )
                    )
                    .ToArray(),
                e.ResourceUpdatedAt,
                e.ResourceDeletedAt
            );

    /*   new ReadModel(
           MessageId.Create(e.Id),
           ConversationId.Create(e.ConversationId),
           IdempotencyId.CreateFromString(e.IdempotencyId),
           MessageSenderId.Create(e.SenderAccount!.PublicId),
           MessageText.CreateValue(e.Text),
           e.SentAt,
           e.EditedAt,
           CommentParentId.CreateOrNull(e.ParentId),
           e
               .Comments
               .AsQueryable()
               .Select(c => CommentId.Create(c.Id))
               .ToArray(),
           e
               .Reactions
               .AsQueryable()
               .Select(r => new ReactionModel(
                       MessageReactionId.Create(r.Id),
                       MessageId.Create(r.MessageId),
                       ReactionSymbol.CreateValue(r.Emoji),
                       ReactorId.Create(r.ReactorAccountResourceId)
                   )
               )
               .ToArray()
       );*/

    private static Message PopulateEntity(MessageRoot root) =>
        new()
        {
            Id = root.Id.Value,
            IdempotencyId = root.IdempotencyId.Value,
            ConversationId = root.ConversationId.Value,
            SenderAccountId = root.SenderId.Value,
            ParentId = root.ParentId?.Value,
            Text = root.Content.Text.Value,
            SentAt = root.Content.SentAt,
            EditedAt = root.Content.EditedAt,
            ResourceCreatedAt = root.ResourceCreatedAt,
            ResourceUpdatedAt = root.ResourceUpdatedAt,
            ResourceDeletedAt = root.ResourceSoftDeletedAt,
        };

    private static Reaction PopulateReaction(
        MessageReaction reaction,
        MessageId messageId
    ) => new()
    {
        Id = reaction.Id.Value,
        MessageId = messageId.Value,
        ReactorAccountResourceId = reaction.ReactorId.Value,
        Emoji = reaction.Symbol.Value,
    };

    private Expression<Action<AddOrUpdateOptions<Message>>> MessageOptions =>
        field ??=
            opt => opt
                .ExcludeFromAdd(e => new
                    {
                        e.CreatedAt,
                        e.UpdatedAt,
                        e.ResourceDeletedAt,
                        e.ResourceUpdatedAt,
                        e.EditedAt
                    }
                )
                .ExcludeFromUpdate(e => new
                    {
                        e.Id,
                        e.IdempotencyId,
                        e.ConversationId,
                        e.ParentId,
                        e.SentAt,
                        e.ResourceCreatedAt
                    }
                );

    private Expression<Action<AddOrUpdateOptions<Reaction>>> ReactionOptions =>
        field ??=
            opt => opt.ExcludeFromAdd(e => new
                {
                    e.CreatedAt,
                    e.UpdatedAt,
                    e.DeletedAt
                }
            );
}