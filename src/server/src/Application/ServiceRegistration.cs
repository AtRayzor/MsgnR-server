using System.Threading.Channels;
using Mediator;
using MessengeR.Server.Services.Account.Messaging;
using MessengeR.Server.Services.Pipeline;
using MessengeR.Server.Services.Result;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.DependencyInjection.Extensions;

namespace MessengeR.Server.Services;

public static class ServiceRegistration
{
    extension(IServiceCollection services)
    {
        public IServiceCollection AddUseCases()
        {
            services.AddMediator(options =>
            {
                options.Namespace = "MessageR.Server.Application.Mediator";
                options.ServiceLifetime = ServiceLifetime.Scoped;
                options.GenerateTypesAsInternal = true;
                options.PipelineBehaviors = [typeof(UseCaseResultLoggingBehavior<,,>)];
            });

            services.AddSingleton(
                typeof(IUseCaseResultLoggingBehavior<,,>),
                typeof(UseCaseResultLoggingBehavior<,,>)
            );

            return services;
        }

        public IServiceCollection AddMessageEventChannel()
        {
            var channel = Channel.CreateUnbounded<MessageEvent?>();
            services.TryAddSingleton(_ => channel.Writer);
            services.TryAddSingleton(_ => channel.Reader);

            return services;
        }
    }
}
