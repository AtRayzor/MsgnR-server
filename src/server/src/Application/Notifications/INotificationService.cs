namespace MessengeR.Server.Services.Notifications;

public interface INotificationService
{
    Task SendNotificationAsync(NotificationRequest request, CancellationToken ct = default);
}
