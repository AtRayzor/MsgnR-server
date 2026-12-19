using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Conversation.Specs;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Conversations.Mappers;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.UseCases;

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

        return UseCaseResult.Success(readModel.ToDto());
    }
}
