using MessengeR.Server.Services.Notifications;
using Microsoft.AspNetCore.SignalR;

namespace MessageR.Server.Api.Hub;

public static class ServiceRegistration
{
    extension(IServiceCollection services)
    {
        public IServiceCollection AddHubSupportServices()
        {
            services
                .AddSingleton<IInstallationTracker,
                    InMemoryInstallationTracker>();
            services.AddSingleton<INotificationService, NotificationService>();
            services
                .AddSingleton<IUserIdProvider, AppInstallationUserIdProvider>();

            return services;
        }
    }
}