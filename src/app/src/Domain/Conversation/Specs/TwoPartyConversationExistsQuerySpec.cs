using System.Linq.Expressions;
using MsgnR.Server.Domain.Abstractions.Specs;

namespace MsgnR.Server.Domain.Conversation.Specs;

public class TwoPartyConversationCheckQuerySpec
    : IQuerySpecification<MsgnR.Server.Core.PersistenceModels.Conversation, bool>
{
    public static TwoPartyConversationCheckQuerySpec Create(
        GroupMemberId member0,
        GroupMemberId member1
    ) =>
        new()
        {
            Predicate = e =>
                e.MemberAccounts.Count == 2
                && e.MemberAccounts.AsQueryable().Any(ma => ma.PublicId == member0.Value)
                && e.MemberAccounts.AsQueryable().Any(ma => ma.PublicId == member1.Value),
        };

    public Expression<Func<MsgnR.Server.Core.PersistenceModels.Conversation, bool>> Predicate
    {
        get;
        private init;
    } = null!;

    public Expression<Func<MsgnR.Server.Core.PersistenceModels.Conversation, bool>> Projection =>
        _ => true;
}
