using System.Linq.Expressions;
using MessageR.Server.Core;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;

namespace MessageR.Server.Domain.Conversation.Specs;

public class ConversationInstallationIdsQuerySpec : IQuerySpecification<
    Core.PersistenceModels.Conversation,
    ConversationInstallationIdsReadModel>
{
    private ConversationInstallationIdsQuerySpec(
        Expression<Func<Core.PersistenceModels.Conversation, bool>> predicate
    )
    {
        Predicate = predicate;
    }

    public Expression<Func<Core.PersistenceModels.Conversation, bool>> Predicate
    {
        get;
    }

    public Expression<Func<Core.PersistenceModels.Conversation,
        ConversationInstallationIdsReadModel>> Projection =>
        field ??= e => new ConversationInstallationIdsReadModel(
            ConversationId.Create(e.Id),
            e
                .MemberAccounts
                .AsQueryable()
                .SelectMany(ma =>
                    ma.RegisteredInstallations.Select(ri =>
                        AppInstallationClientId.CreateValue(ri.InstallationId)
                    )
                )
                .ToArray()
        );

    public static ConversationInstallationIdsQuerySpec Create(
        ConversationId conversationId
    ) => new(e => e.Id == conversationId.Value);
}