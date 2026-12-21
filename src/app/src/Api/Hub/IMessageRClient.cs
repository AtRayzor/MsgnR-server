using Microsoft.AspNetCore.Authorization;
using MsgnR.Server.Services.Notifications;

namespace MsgnR.Server.Api.Hub;

public interface IMessageRClient
{
    Task ConfirmConnectionAsync();

    [Authorize]
    Task<string> ReceiveNotificationAsync(NotificationBody body);

    Task<string> ReceivePublicNotificationAsync(NotificationBody body);
}
