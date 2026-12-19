using MessageR.Server.Core.Utils;
using MessageR.Server.Startup;

namespace MessageR.Server.Api.Startup.Tasks;

public static class DefaultTaskRegistration
{
    extension(IServiceCollection services)
    {
        public IServiceCollection AddDefaultTasks()
        {
            services.AddSingleton(GetSuperUserOptions);
            services.AddSingleton(GetTestUserOptions);

            services.AddTaskQueue(tasks =>
                tasks
                    .RegisterTask<MigrationTask>()
                    .RegisterTask<UserRoleSeedingTask>()
                    .RegisterTask<SuperUserSeedingTask>()
                    .RegisterTask<TestUsersSeedingTask>()
            );

            return services;
        }
    }

    private static SuperUserOptions GetSuperUserOptions(IServiceProvider serviceProvider) =>
        serviceProvider
            .GetRequiredService<IConfiguration>()
            .GetSection(SuperUserOptions.SuperUserSection)
            .Get<SuperUserOptions>()
        ?? throw new InvalidOperationException("The super user options are not available.");

    private static TestUserOptions GetTestUserOptions(IServiceProvider serviceProvider) =>
        serviceProvider
            .GetRequiredService<IConfiguration>()
            .GetSection(TestUserOptions.TestUsersSection)
            .Get<TestUserOptionsItem[]>()
            .Let(items => new TestUserOptions(items ?? []))
        ?? throw new InvalidOperationException("The super user options are not available.");
}
