using MessengeR.Server.Services.Notifications;

namespace MessageR.Server.Api.Startup;

public class MessagesNotificationBackgroundService(IServiceProvider serviceProvider)
    : BackgroundService
{
    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        await using var scope = serviceProvider.CreateAsyncScope();
        var notificationExchange = scope.ServiceProvider.GetRequiredService<NotificationExchange>();
        await notificationExchange.RunAsync(stoppingToken);
    }
}
