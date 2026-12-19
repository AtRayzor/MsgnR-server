using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Conversation.Specs;
using MessageR.Server.Domain.Messages.Specs;
using MessengeR.Server.Services.Conversations.Mappers;
using MessengeR.Server.Services.Conversations.Messages.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.Messages.UseCases;

public class MessageQueryHandler(IReadRepository<Message> readRepository)
    : IUseCaseQueryHandler<MessageQueryDto, MessagesQueryResponseDto>
{
    public async ValueTask<UseCaseResult<MessagesQueryResponseDto>> Handle(
        MessageQueryDto query,
        CancellationToken cancellationToken
    )
    {
        var spec = MessageQuerySpec.Create(query.Id);

        if (await readRepository.ReadAsync(spec, cancellationToken) is not { } readModel)
        {
            return UseCaseResult.Failure<MessagesQueryResponseDto>(
                "The requested message was not found.",
                statusCode: 404
            );
        }

        return UseCaseResult.Success(readModel.ToDto());
    }
}
