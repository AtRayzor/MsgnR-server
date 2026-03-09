using System.Linq.Expressions;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Conversation.Specs;

public class MessageQuerySpec(ConversationMessageId id)
    : IQuerySpecification<Message, ConversationMessageReadModel>
{
    public Expression<Func<Message, bool>> Predicate => field ??= e => e.Id == id.Value;
    public Expression<Func<Message, ConversationMessageReadModel>> Projection =>
        field ??= e => new ConversationMessageReadModel(
            ConversationMessageId.Create(e.Id),
            MessageText.CreateValue(e.Text),
            MessageSenderId.Create(e.SenderAccount!.PublicId),
            DisplayName.CreateValueOrNull(e.SenderAccount!.DisplayName),
            e.SentAt,
            e.EditedAt
        );
}
