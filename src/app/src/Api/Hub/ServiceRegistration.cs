using Microsoft.AspNetCore.SignalR;
using MsgnR.Server.Services.Notifications;

namespace MsgnR.Server.Api.Hub;

public static class ServiceRegistration
{
    extension(IServiceCollection services)
    {
        public IServiceCollection AddHubSupportServices()
        {
            services.AddSingleton<IInstallationTracker, InMemoryInstallationTracker>();
            services.AddSingleton<INotificationService, NotificationService>();
            services.AddSingleton<IUserIdProvider, AppInstallationUserIdProvider>();

            return services;
        }
    }
}
