using System.Diagnostics.CodeAnalysis;
using System.Reflection;
using AppHost;
using Aspire.Hosting;
using Aspire.Hosting.ApplicationModel;
using Aspire.Hosting.Testing;
using MessageR.Server.Infrastructure.Db;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Http.Resilience;
using Projects;
using Xunit;

namespace MessageR.Tools.TestUtils;

public class AppHostFixture : IAsyncLifetime
{
    [field: AllowNull, MaybeNull]
    private TaskCompletionSource Tcs => field ??= new TaskCompletionSource();
    private DistributedApplication? _app;
    private PostgresDatabaseResource? _postgresServerResource;

    [field: AllowNull, MaybeNull]
    public string MailServiceUrl
    {
        get => field ?? throw new InvalidOperationException();
        private set;
    }

    public DistributedApplication App =>
        _app ?? throw new InvalidOperationException("The fixture has not been initialized.");

    // Aspire distributed application services
    public IServiceProvider Services => App.Services;

    public AsyncServiceScope CreateServiceScope() => App.Services.CreateAsyncScope();

    public HttpClient CreateClient() => App.CreateHttpClient(IntegrationNames.Server);

    public async ValueTask InitializeAsync()
    {
        var ct = TestContext.Current.CancellationToken;
        var builder = await DistributedApplicationTestingBuilder.CreateAsync<MessageR_Server_Api>(
            [], //["--environment=Testing", "--urls", "\"http://localhost:50500\""],
            configureBuilder: (options, settings) =>
            {
                options.DisableDashboard = false;
                options.AllowUnsecuredTransport = true;
                options.EnableResourceLogging = true;
                settings.EnvironmentName = "Testing";
            },
            cancellationToken: ct
        );

        RemoveUnneededResources(
            builder.Resources,
            IntegrationNames.Client,
            $"{IntegrationNames.Client}-installer"
        );

        builder.Services.ConfigureHttpClientDefaults(config =>
        {
            config.AddStandardResilienceHandler(options =>
            {
                var timeout = TimeSpan.FromMinutes(10);
                options.AttemptTimeout.Timeout = timeout;
                options.TotalRequestTimeout.Timeout = 3 * timeout;
                options.CircuitBreaker.SamplingDuration = 2 * timeout;
                options.Retry = new HttpRetryStrategyOptions { MaxRetryAttempts = 1 };
            });
        });

        _postgresServerResource =
            builder
                .Resources.OfType<PostgresDatabaseResource>()
                .SingleOrDefault(r => r.Name == IntegrationNames.Db)
            ?? throw new InvalidOperationException("The postgres resource was not found.");

        builder.Services.AddDbContextFactory<MessageRDbContext>(options =>
        {
            var connectionString = _postgresServerResource
                .ConnectionStringExpression.GetValueAsync(ct)
                .Result;

            options.UseNpgsql(connectionString);
        });

        var seederInterfaceType = typeof(IDbSeeder);

        foreach (var (contextType, seederType) in GetSeederTypes())
        {
            builder.Services.AddSingleton(contextType);
            builder.Services.AddScoped(seederInterfaceType, seederType);
        }

        _app = await builder.BuildAsync(ct);
        await App.StartAsync(ct).ConfigureAwait(ConfigureAwaitOptions.None); //.WaitAsync(TimeSpan.FromSeconds(30), ct);
        //await App.ResourceNotifications.WaitForResourceHealthyAsync("Api", CancellationToken.None);
        var notificationService = App.Services.GetRequiredService<ResourceNotificationService>();
        await notificationService.WaitForResourceHealthyAsync(
            IntegrationNames.Db,
            cancellationToken: ct
        );
        await notificationService.WaitForResourceHealthyAsync(
            IntegrationNames.Server,
            cancellationToken: ct
        );

        using var scope = App.Services.CreateScope();

        foreach (var seeder in scope.ServiceProvider.GetServices(seederInterfaceType))
        {
            if (seeder is not IDbSeeder dbSeeder)
            {
                continue;
            }

            await dbSeeder.SeedAsync();
        }
    }

    public Task WaitForStartup() => Tcs.Task;

    public async Task WaitForClientAsync() =>
        await App
            .ResourceNotifications.WaitForResourceHealthyAsync("Client")
            .ConfigureAwait(ConfigureAwaitOptions.None);

    public async ValueTask DisposeAsync()
    {
        if (_app is null)
        {
            return;
        }

        await _app.StopAsync();
        await _app.DisposeAsync();
    }

    private static void RemoveUnneededResources(
        IResourceCollection resources,
        params string[] resourceNames
    )
    {
        foreach (
            var resource in resourceNames
                .LeftJoin(resources, r => r, r => r.Name, (_, r) => r)
                .OfType<Resource>()
        )
        {
            resources.Remove(resource);
        }
    }

    private IEnumerable<(Type ContextType, Type SeederType)> GetSeederTypes()
    {
        var testAssembly =
            AppDomain
                .CurrentDomain.GetAssemblies()
                .SingleOrDefault(a => a.FullName == TestContext.Current.TestAssembly?.AssemblyName)
            ?? throw new InvalidOperationException("The test assembly could not be determined.");

        return testAssembly
            .GetTypes()
            .Where(t =>
                t.CustomAttributes.Any(ca => ca.AttributeType == typeof(DataContextAttribute))
            )
            .SelectMany(GetSeederTypesForContext);

        IEnumerable<(Type ContextType, Type SeederType)> GetSeederTypesForContext(Type contextType)
        {
            var seederType = typeof(DbSeeder<>).MakeGenericType(contextType);

            return testAssembly
                .GetTypes()
                .Where(t => t.IsAssignableTo(seederType))
                .Select(st => (contextType, st));
        }
    }
}
