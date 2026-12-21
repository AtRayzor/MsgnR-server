namespace MsgnR.Server.Services.Notifications;

public interface INotificationService
{
    Task SendNotificationAsync(NotificationRequest request, CancellationToken ct = default);
}
