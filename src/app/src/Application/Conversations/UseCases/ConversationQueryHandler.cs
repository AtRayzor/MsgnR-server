using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Conversation.Specs;
using MsgnR.Server.Services.Conversations.DTOs;
using MsgnR.Server.Services.Conversations.Mappers;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Conversations.UseCases;

public class ConversationQueryHandler(IReadRepository<Conversation> readRepository)
    : IUseCaseQueryHandler<ConversationQueryDto, ConversationQueryResponseDto>
{
    public async ValueTask<UseCaseResult<ConversationQueryResponseDto>> Handle(
        ConversationQueryDto query,
        CancellationToken cancellationToken
    )
    {
        var spec = ConversationDetailsQuerySpec.Create(query.ConversationId);

        if (await readRepository.ReadAsync(spec, cancellationToken) is not { } readModel)
        {
            return UseCaseResult.Failure<ConversationQueryResponseDto>(
                $"Something went wrong while trying to query the chat with id {query.ConversationId.Value}",
                statusCode: 500
            );
        }

        return UseCaseResult.Success<ConversationQueryResponseDto>(readModel.ToDto());
    }
}
