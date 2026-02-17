using Mediator;
using MessageR.Server.Domain;
using MessageR.Server.Domain.UserConversations;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.UseCases;

internal sealed class UserConversationsQueryHandler(
    IReadRepository<MessageR.Server.Core.PersistenceModels.Account> readRepository
) : IQueryHandler<UserConversationsQueryDto, UseCaseResult<IEnumerable<UserConversationReadModel>>>
{
    public async ValueTask<UseCaseResult<IEnumerable<UserConversationReadModel>>> Handle(
        UserConversationsQueryDto query,
        CancellationToken cancellationToken
    )
    {
        var spec = UserConversationsQuerySpec.Create(query.AccountId);
        if (await readRepository.ReadManyFromAsync(spec, cancellationToken) is not { } readModels)
        {
            return UseCaseResult.Failure<IEnumerable<UserConversationReadModel>>(
                "The query failed to return any results for the conversation."
            );
        }

        return UseCaseResult.Success(readModels);
    }
}
