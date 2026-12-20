using Mediator;
using MessageR.Server.Core;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.Messages.DTOs;
using MessengeR.Server.Services.Notifications;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.Messages.UseCases;

internal sealed class SendMessageRequestHandler(
    IMessageRepository repository,
    INotificationDispatcher<DispatchedMessageNotificationRequest> dispatcher
) : IUseCaseRequestHandler<SendNewMessageRequestDto>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        SendNewMessageRequestDto request,
        CancellationToken cancellationToken
    )
    {
        var message = MessageRoot.New(
            request.Id,
            request.ConversationId,
            request.IdempotencyId,
            request.SenderId,
            request.Text,
            request.SentAt,
            request.ResourceCreatedAt,
            request.ParentId
        );

        try
        {
            if (request.ParentId is { IsEmpty: false } parentId)
            {
                if (await repository.GetAsync(parentId.ToMessageId()) is not { } parentMessage)
                {
                    return UseCaseResult.Failure(
                        "The requested parent message could not be retrieved.",
                        statusCode: 404
                    );
                }

                parentMessage.AddComment(message);
            }

            await repository.StoreAsync(message);
            await dispatcher.DispatchAsync(message.CreateNotificationMessage());

            return UseCaseResult.Success(202);
        }
        catch (Exception e)
        {
            return e;
        }
    }
}
