using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using Startup;

namespace MessageR.Server.Startup;

/// <summary>
/// Extension methods to register and configure the startup task queue.
/// </summary>
public static class TaskRegistration
{
    extension(IServiceCollection services)
    {
        public IServiceCollection AddTaskQueue(Action<TaskQueueBuilder> buildAction)
        {
            services.AddSingleton<TaskQueue>(TaskQueueFactory);

            return services;

            TaskQueue TaskQueueFactory(IServiceProvider serviceProvider)
            {
                var builder = new TaskQueueBuilder(serviceProvider);
                buildAction?.Invoke(builder);

                return builder.BuildQueue();
            }
        }

        public IServiceCollection AddDefaultTasks()
        {
            services.AddSingleton<SuperUserOptions>(sp =>
            {
                var config = sp.GetRequiredService<IConfiguration>();

                return config.GetSection(SuperUserOptions.SuperUserSection).Get<SuperUserOptions>()
                    ?? throw new InvalidOperationException(
                        "The super user options are not available."
                    );
            });

            services.AddTaskQueue(tasks =>
                tasks
                    .RegisterTask<MigrationTask>()
                    .RegisterTask<UserRoleSeedingTask>()
                    .RegisterTask<SuperUserSeedingTask>()
            );

            return services;
        }
    }
}
