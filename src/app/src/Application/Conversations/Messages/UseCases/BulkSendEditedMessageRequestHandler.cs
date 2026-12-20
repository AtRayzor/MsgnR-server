using Mediator;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.Messages.DTOs;
using MessengeR.Server.Services.Notifications;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.Messages.UseCases;

internal sealed class BulkSendEditedMessageRequestHandler(
    IMessageRepository repository,
    INotificationDispatcher<DispatchedMultipleMessagesNotificationRequest>
        dispatcher
) : IUseCaseRequestHandler<BulkSendMessagesRequestDto.Edited>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        BulkSendMessagesRequestDto.Edited request,
        CancellationToken cancellationToken
    )
    {
        var rootRequestPairs =
            (await repository.GetAllAsync(
                request.SubRequests.Select(sub => sub.Id)
            ))
            .Join(
                request.SubRequests,
                root => root.Id,
                sub => sub.Id,
                (root, sub) => (root, sub)
            )
            .ToList();

        foreach (var (root, (_, text, editedAt, resourceUpdatedAt)) in
                 rootRequestPairs)
        {
            root.UpdateText(text, editedAt, resourceUpdatedAt);
        }

        var messages = rootRequestPairs.Select(t => t.root).ToList();

        await repository.StoreAllAsync(messages);
        await dispatcher.DispatchAsync(
            messages.CreateNotificationMessageForAll()
        );

        return UseCaseResult.Success();
    }
}