using System.Linq.Expressions;
using MessageR.Server.Core;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;

namespace MessageR.Server.Domain.Conversation.Specs;

public sealed class ConversationQuerySpecification
    : SyncQuerySpecification<
        Core.PersistenceModels.Conversation,
        ConversationReadModel,
        ConversationQuerySpecification
    >
{
    public override Expression<
        Func<Core.PersistenceModels.Conversation, ConversationReadModel>
    > Projection =>
        field ??= e => new ConversationReadModel(
            ConversationId.Create(e.Id),
            GroupId.Create(e.GroupId),
            e.Memberships.Where(m => m.ConversationOwnedByAccount)
                .Select(m => ConversationOwnerId.Create(m.AccountResourceId))
                .Single(),
            e.GroupName != null ? GroupName.CreateValue(e.GroupName) : null,
            e.MemberAccounts.AsQueryable().Select(m => GroupMemberId.Create(m.Id)).ToList(),
            e.Messages.Count,
            e.ResourceCreatedAt,
            e.ResourceUpdatedAt,
            e.ResourceDeletedAt
        );

    public static ConversationQuerySpecification Create(ConversationId id) =>
        new() { Predicate = e => e.Id == id.Value };

    public static ConversationQuerySpecification Create(
        UserAccountId accountId,
        DateTimeOffset afterTime
    ) =>
        new()
        {
            Predicate = e =>
                e.MemberAccounts.AsQueryable().Any(a => a.Id == accountId.Value)
                && (
                    e.ResourceCreatedAt > afterTime
                    || e.ResourceUpdatedAt > afterTime
                    || e.ResourceDeletedAt > afterTime
                ),
        };
}
