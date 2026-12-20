using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Conversation.Specs;
using MessengeR.Server.Services.Contacts.DTOs;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Conversations.Mappers;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.UseCases;

public class ConversationBulkQueryHandler(IReadRepository<Conversation> readRepository)
    : IUseCaseQueryHandler<ConversationBulkQueryDto, IEnumerable<ConversationQueryResponseDto>>
{
    public async ValueTask<UseCaseResult<IEnumerable<ConversationQueryResponseDto>>> Handle(
        ConversationBulkQueryDto query,
        CancellationToken cancellationToken
    )
    {
        try
        {
            var spec = ConversationDetailsQuerySpec.Create(query.AccountId, query.AfterTime);

            return UseCaseResult.Success(
                (await readRepository.ReadManyAsync(spec, cancellationToken)).Select(model =>
                    model.ToDto()
                )
            );
        }
        catch (Exception e)
        {
            return e;
        }
    }
}
