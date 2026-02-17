using System.Linq.Expressions;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Conversation.Specs;

public class ConversationMessageQuerySpecification(
    ConversationId conversationId,
    int skip = -1,
    int take = -1
)
    : IQuerySpecification<Message, ConversationMessageReadModel>,
        IOrderable<Message>,
        IPaginated<Message>
{
    public Expression<Func<Message, bool>> Predicate =>
        field ??= e => e.Conversation!.Id == conversationId.Value;

    public Expression<Func<Message, ConversationMessageReadModel>> Projection =>
        field ??= e => new ConversationMessageReadModel(
            ConversationMessageId.Create(e.Id),
            MessageText.CreateValue(e.Text),
            MessageSenderId.Create(e.SenderAccountId),
            DisplayName.CreateValueOrNull(e.SenderAccount!.DisplayName),
            e.SentAt,
            e.EditedAt
        );

    public OrderDirection Direction { get; } = OrderDirection.Descending;

    public Expression<Func<Message, object>> OrderBy =>
        field ??= e => e.EditedAt == null ? e.SentAt : e.EditedAt!;

    public int Skip { get; } = skip;
    public int Take { get; } = take;
}
