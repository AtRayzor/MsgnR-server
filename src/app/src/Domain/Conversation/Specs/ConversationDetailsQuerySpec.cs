using System.Linq.Expressions;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions.Specs;
using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Domain.Conversation.Specs;

public class ConversationDetailsQuerySpec
    : IBulkQuerySpecification<
        ConversationId,
        MsgnR.Server.Core.PersistenceModels.Conversation,
        ConversationDetailReadModel,
        ConversationDetailsQuerySpec
    >
{
    private ConversationDetailsQuerySpec(
        Expression<Func<MsgnR.Server.Core.PersistenceModels.Conversation, bool>> predicate
    )
    {
        Predicate = predicate;
    }

    public static ConversationDetailsQuerySpec Create(IEnumerable<ConversationId> ids) =>
        new(e => ids.AsQueryable().Any(id => id.Value == e.Id));

    public static ConversationDetailsQuerySpec Create(
        UserAccountId accountId,
        DateTimeOffset afterTime
    ) =>
        new(e =>
            e.MemberAccounts.AsQueryable().Any(a => a.Id == accountId.Value)
            && (e.CreatedAt > afterTime || e.UpdatedAt > afterTime || e.DeletedAt > afterTime)
        );

    public static ConversationDetailsQuerySpec Create(UserAccountId accountId) =>
        new(e => e.MemberAccounts.Any(ma => ma.Id == accountId.Value));

    public static ConversationDetailsQuerySpec Create(ConversationId conversationId) =>
        new(e => e.Id == conversationId.Value);

    public Expression<
        Func<MsgnR.Server.Core.PersistenceModels.Conversation, bool>
    > Predicate { get; }

    public Expression<
        Func<MsgnR.Server.Core.PersistenceModels.Conversation, ConversationDetailReadModel>
    > Projection =>
        field ??= e => new ConversationDetailReadModel(
            Id: ConversationId.Create(e.Id),
            OwnerId: e.Memberships.AsQueryable()
                .Where(m => m.ConversationOwnedByAccount)
                .Select(m => ConversationOwnerId.Create(m.AccountResourceId))
                .Single(),
            GroupId: GroupId.Create(e.GroupId),
            GroupName: GroupName.CreateValueOrNull(e.GroupName),
            FallbackColor: FallbackColor.CreateValueOrNull(e.FallbackColor),
            MemberIds: e.MemberAccounts.AsQueryable()
                .Select(ma => GroupMemberId.Create(ma.PublicId))
                .ToArray(),
            MessageIds: e.Messages.AsQueryable()
                .Select(m => ConversationMessageId.Create(m.Id))
                .ToArray()
        );
}
