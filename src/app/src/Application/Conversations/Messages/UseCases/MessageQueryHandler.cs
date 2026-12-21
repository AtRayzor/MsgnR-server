using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Messages.Specs;
using MsgnR.Server.Services.Conversations.Mappers;
using MsgnR.Server.Services.Conversations.Messages.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Conversations.Messages.UseCases;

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

        return UseCaseResult.Success<MessagesQueryResponseDto>(readModel.ToDto());
    }
}
