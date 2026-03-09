using System.Linq.Expressions;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Conversation.Specs;

public class ConversationMessageQuerySpecification(
    ConversationId conversationId,
    DateTimeOffset after = default,
    int skip = -1,
    int take = -1
)
    : IQuerySpecification<Message, ConversationMessageReadModel>,
        IOrderable<Message>,
        IPaginated<Message>
{
    public Expression<Func<Message, bool>> Predicate =>
        field ??= e => e.Conversation!.Id == conversationId.Value && e.SentAt > after;

    public Expression<Func<Message, ConversationMessageReadModel>> Projection =>
        field ??= e => new ConversationMessageReadModel(
            ConversationMessageId.Create(e.Id),
            MessageText.CreateValue(e.Text),
            MessageSenderId.Create(e.SenderAccount!.PublicId),
            DisplayName.CreateValueOrNull(e.SenderAccount!.DisplayName),
            e.SentAt,
            e.EditedAt
        );

    public OrderDirection Direction { get; } = OrderDirection.Ascending;

    public Expression<Func<Message, object>> OrderBy => field ??= e => e.SentAt;

    public int Skip { get; } = skip;
    public int Take { get; } = take;
}
