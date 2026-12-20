using Mediator;
using MessageR.Server.Core;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.Messages.DTOs;
using MessengeR.Server.Services.Notifications;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.Messages.UseCases;

internal sealed class BulkSendNewMessagesRequestHandler(
    IMessageRepository repository,
    INotificationDispatcher<DispatchedMultipleMessagesNotificationRequest> dispatcher
) : IUseCaseRequestHandler<BulkSendMessagesRequestDto.New>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        BulkSendMessagesRequestDto.New request,
        CancellationToken cancellationToken
    )
    {
        var messages = request
            .SubRequests.Select(m =>
                MessageRoot.New(
                    m.Id,
                    m.ConversationId,
                    m.IdempotencyId,
                    m.SenderId,
                    m.Text,
                    m.SentAt,
                    m.ResourceCreatedAt,
                    m.ParentId
                )
            )
            .ToArray();

        try
        {
            await repository.StoreAllAsync(messages);
            await dispatcher.DispatchAsync(messages.CreateNotificationMessageForAll());

            return UseCaseResult.Success();
        }
        catch (Exception e)
        {
            return e;
        }
    }
}
