using MessengeR.Server.Services.Notifications;
using Microsoft.AspNetCore.Authorization;

namespace MessageR.Server.Api.Hub;

public interface IMessageRClient
{
    Task ConfirmConnectionAsync();

    [Authorize]
    Task<string> ReceiveNotificationAsync(NotificationBody body);

    Task<string> ReceivePublicNotificationAsync(NotificationBody body);
}
