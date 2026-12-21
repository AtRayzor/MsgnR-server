using System.Linq.Expressions;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Abstractions.Specs;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Conversation;

namespace MsgnR.Server.Domain.Messages.Specs;

public class MessageQuerySpec
    : SyncQuerySpecification<Message, ConversationMessageReadModel, MessageQuerySpec>,
        IBulkQuerySpecification<MessageId, Message, ConversationMessageReadModel, MessageQuerySpec>
{
    public static MessageQuerySpec Create(MessageId id) =>
        new() { Predicate = e => e.Id == id.Value };

    public static MessageQuerySpec Create(UserAccountId accountId, DateTimeOffset afterTime) =>
        new()
        {
            Predicate = e =>
                e.Conversation!.MemberAccounts.Any(m => m.Id == accountId.Value)
                && (e.CreatedAt > afterTime || e.UpdatedAt > afterTime || e.DeletedAt > afterTime),
        };

    static MessageQuerySpec IBulkQuerySpecification<
        MessageId,
        Message,
        ConversationMessageReadModel,
        MessageQuerySpec
    >.Create(IEnumerable<MessageId> ids)
    {
        throw new NotImplementedException();
    }

    static MessageQuerySpec IBulkQuerySpecification<MessageId, Message, MessageQuerySpec>.Create(
        IEnumerable<MessageId> ids
    )
    {
        throw new NotImplementedException();
    }

    public static MessageQuerySpec Create(
        ConversationId conversationId,
        DateTimeOffset after = default
    ) => new() { Predicate = e => e.Conversation!.Id == conversationId.Value && e.SentAt > after };

    public override Expression<Func<Message, ConversationMessageReadModel>> Projection =>
        field ??= e => new ConversationMessageReadModel(
            MessageId.Create(e.Id),
            IdempotencyId.CreateFromString(e.IdempotencyId),
            ConversationId.Create(e.ConversationId),
            MessageText.CreateValue(e.Text),
            MessageSenderId.Create(e.SenderAccount!.PublicId),
            CommentParentId.CreateOrNull(e.ParentId),
            e.Comments.AsQueryable().Select(c => CommentId.Create(c.Id)).ToArray(),
            DisplayName.CreateValueOrNull(e.SenderAccount!.DisplayName),
            e.Photos.AsQueryable()
                .Select(p => new MessageImageReadModel(
                    MessageImageId.Create(p.Id),
                    FileHandle.Create(p.FileName!, p.Extension!),
                    MediaUrl.CreateValue(p.Url!),
                    AltText.CreateValue(p.AltText!),
                    DescriptionText.CreateValue(p.Description!)
                ))
                .ToArray(),
            e.Reactions.AsQueryable()
                .Select(r => new ReactionReadModel(
                    ReactionSymbol.CreateValue(r.Emoji),
                    ReactorId.Create(r.ReactorAccountResourceId)
                ))
                .ToArray(),
            e.SentAt,
            e.EditedAt,
            e.ResourceCreatedAt,
            e.ResourceUpdatedAt,
            e.ResourceDeletedAt
        );
}
