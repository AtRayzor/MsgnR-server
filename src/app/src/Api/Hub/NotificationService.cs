using MessengeR.Server.Services.Notifications;
using Microsoft.AspNetCore.SignalR;

namespace MessageR.Server.Api.Hub;

internal sealed class NotificationService(
    IInstallationTracker installationTracker,
    IHubContext<MessageRHub, IMessageRClient> hubContext,
    ILogger<NotificationService> logger
) : INotificationService
{
    public async Task SendNotificationAsync(
        NotificationRequest request,
        CancellationToken ct = default
    )
    {
        var notificationId = request.Body.NotificationId;

        if (
            installationTracker.GetMatchingConnections(request.Fids).ToArray()
            is not { Length: > 0 } connectionIds
        )
        {
            return;
        }

        _ = Task.Run(
            () => RunNotificationTask(notificationId, request.Body, connectionIds, ct),
            ct
        );
    }

    private async Task RunNotificationTask(
        string notificationId,
        NotificationBody body,
        string[] connectionIds,
        CancellationToken ct
    )
    {
        foreach (var id in connectionIds)
        {
            ct.ThrowIfCancellationRequested();

            Func<NotificationBody, Task<string>> clientFunction = body switch
            {
                TokenVerificationNotificationBody => hubContext
                    .Clients.Client(id)
                    .ReceivePublicNotificationAsync,
                _ => hubContext.Clients.Client(id).ReceiveNotificationAsync,
            };

            try
            {
                if (
                    await clientFunction(body) is not { } returnedNotificationId
                    || returnedNotificationId != notificationId
                )
                {
                    logger.LogDebug(
                        "The client with id {clientId} did not receive the request.",
                        id
                    );
                }
            }
            catch (IOException ioException)
            {
                logger.LogError("The following exception occured.\n{}", ioException.Message);
            }
            catch (Exception exc)
            {
                logger.LogError("The following exception occured.\n{}", exc.Message);
                // Suppress exceptions
            }
        }
    }
}
