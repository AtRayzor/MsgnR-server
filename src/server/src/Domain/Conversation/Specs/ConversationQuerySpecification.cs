using System.Linq.Expressions;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Conversation.Specs;

public sealed class ConversationQuerySpecification(ConversationId id)
    : IQuerySpecification<Core.PersistenceModels.Conversation, ConversationReadModel>
{
    public Expression<Func<Core.PersistenceModels.Conversation, bool>> Predicate =>
        field ??= e => e.Id == id.Value;

    public Expression<
        Func<Core.PersistenceModels.Conversation, ConversationReadModel>
    > Projection =>
        field ??= e => new ConversationReadModel(
            ConversationId.Create(e.Id),
            GroupId.Create(e.GroupId),
            ConversationOwnerId.Create(e.OwnerAccountId),
            e.GroupName != null ? GroupName.CreateValue(e.GroupName) : null,
            e.MemberAccounts.AsQueryable().Select(m => GroupMemberId.Create(m.Id)).ToList(),
            e.Messages.Count
        );
}
