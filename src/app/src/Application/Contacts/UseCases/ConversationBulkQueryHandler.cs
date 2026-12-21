using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Conversation.Specs;
using MsgnR.Server.Services.Contacts.DTOs;
using MsgnR.Server.Services.Conversations.DTOs;
using MsgnR.Server.Services.Conversations.Mappers;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Contacts.UseCases;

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
                (await readRepository.ReadManyAsync(spec, cancellationToken)).Select<
                    ConversationDetailReadModel,
                    ConversationQueryResponseDto
                >(model => model.ToDto())
            );
        }
        catch (Exception e)
        {
            return e;
        }
    }
}
