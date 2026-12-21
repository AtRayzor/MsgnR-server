using System.Linq.Expressions;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions.Specs;
using MsgnR.Server.Domain.Installation;

namespace MsgnR.Server.Domain.Conversation.Specs;

public class ConversationInstallationIdsQuerySpec
    : IQuerySpecification<
        MsgnR.Server.Core.PersistenceModels.Conversation,
        ConversationInstallationIdsReadModel
    >
{
    private ConversationInstallationIdsQuerySpec(
        Expression<Func<MsgnR.Server.Core.PersistenceModels.Conversation, bool>> predicate
    )
    {
        Predicate = predicate;
    }

    public Expression<
        Func<MsgnR.Server.Core.PersistenceModels.Conversation, bool>
    > Predicate { get; }

    public Expression<
        Func<MsgnR.Server.Core.PersistenceModels.Conversation, ConversationInstallationIdsReadModel>
    > Projection =>
        field ??= e => new ConversationInstallationIdsReadModel(
            ConversationId.Create(e.Id),
            e.MemberAccounts.AsQueryable()
                .SelectMany(ma =>
                    ma.RegisteredInstallations.Select(ri =>
                        AppInstallationClientId.CreateValue(ri.InstallationId)
                    )
                )
                .ToArray()
        );

    public static ConversationInstallationIdsQuerySpec Create(ConversationId conversationId) =>
        new(e => e.Id == conversationId.Value);
}
