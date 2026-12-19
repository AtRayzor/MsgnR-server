using Mediator;
using MessengeR.Server.Services.Account.Messaging;
using MessengeR.Server.Services.Notifications;
using MessengeR.Server.Services.Pipeline;
using Microsoft.Extensions.DependencyInjection;

namespace MessengeR.Server.Services;

public static class ServiceRegistration
{
    extension(IServiceCollection services)
    {
        public IServiceCollection AddUseCases()
        {
            services.AddSingleton(
                typeof(IPipelineBehavior<,>),
                typeof(UseCaseResultLoggingBehavior<,>)
            );

            services.AddMediator(options =>
            {
                options.Namespace = "MessageR.Server.Application.Mediator";
                options.ServiceLifetime = ServiceLifetime.Scoped;
                options.GenerateTypesAsInternal = true;
                options.PipelineBehaviors = [typeof(UseCaseResultLoggingBehavior<,>)];
            });

            /*services.AddSingleton(
                typeof(IUseCaseResultLoggingBehavior<,,>),
                typeof(UseCaseResultLoggingBehavior<,,>)
            );*/

            return services;
        }

        public IServiceCollection AddApplicationServices()
        {
            services.AddSingleton<SseConnectionManager>();
            services.AddScoped<NotificationExchange>();
            services.AddSingleton<NotificationDispatcher>();
            services.AddSingleton<INotificationDispatcher>(sp =>
                sp.GetRequiredService<NotificationDispatcher>()
            );
            services.AddSingleton<INotificationSource>(sp =>
                sp.GetRequiredService<NotificationDispatcher>()
            );
            //services.AddTransient(typeof(INotificationSource<>), typeof(NotificationDispatcher<>));
            services.AddTransient(
                typeof(INotificationDispatcher<>),
                typeof(NotificationDispatcher<>)
            );
            services.AddSingleton<SendEmailMessageRequestDispatcher>();
            services.AddSingleton<ISendEmailMessageRequestSource>(sp =>
                sp.GetRequiredService<SendEmailMessageRequestDispatcher>()
            );

            return services;
        }
    }
}
