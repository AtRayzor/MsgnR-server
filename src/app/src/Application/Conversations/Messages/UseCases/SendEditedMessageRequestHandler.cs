using Mediator;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.Messages.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.Messages.UseCases;

public class SendEditedMessageRequestHandler(IMessageRepository repository)
    : IUseCaseRequestHandler<SendEditedMessageRequestDto>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        SendEditedMessageRequestDto request,
        CancellationToken cancellationToken
    )
    {
        if (await repository.GetAsync(request.Id) is not { } message)
        {
            return UseCaseResult.Failure(
                "The requested message was not found.",
                statusCode: 404
            );
        }

        message.UpdateText(
            request.Text,
            request.EditedAt,
            request.ResourceUpdatedAt
        );

        await repository.StoreAsync(message);

        return UseCaseResult.Success();
    }
}