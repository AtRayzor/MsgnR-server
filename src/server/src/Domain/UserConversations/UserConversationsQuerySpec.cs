using System.Linq.Expressions;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;

namespace MessageR.Server.Domain.UserConversations;

public class UserConversationsQuerySpec
    : IQuerySpecification<Account, IEnumerable<UserConversationReadModel>>,
        IOrderable<Core.PersistenceModels.Conversation>
{
    private UserConversationsQuerySpec() { }

    public static UserConversationsQuerySpec Create(UserConversationAccountId accountId)
    {
        return new UserConversationsQuerySpec { Predicate = e => e.Id == accountId.Value };
    }

    public Expression<Func<Account, bool>> Predicate { get; private init; }

    public OrderDirection Direction { get; } = OrderDirection.Ascending;

    public Expression<Func<Core.PersistenceModels.Conversation, object>>? OrderBy =>
        field ??= e =>
            e.Messages.AsQueryable().OrderByDescending(m => m.EditedAt ?? m.SentAt).First().SentAt;

    public Expression<Func<Account, IEnumerable<UserConversationReadModel>>> Projection =>
        field ??= e =>
            e.Conversations.AsQueryable()
                .Select(c => new UserConversationReadModel(
                    UserConversationId.Create(c.Id),
                    GroupId.Create(c.GroupId),
                    GroupName.CreateValueOrNull(c.GroupName),
                    c.Messages.AsQueryable()
                        .OrderBy(m => m.SentAt)
                        .Select(m => new UserConversationReadModel.LatestMessageModel(
                            ConversationMessageId.Create(m.Id),
                            MessageText.CreateValue(m.Text),
                            MessageSenderId.Create(m.SenderAccount!.PublicId),
                            DisplayName.CreateValueOrNull(m.SenderAccount!.DisplayName),
                            m.SentAt,
                            m.EditedAt
                        ))
                        .ToList()
                ));
}
