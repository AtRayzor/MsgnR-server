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
using Microsoft.Extensions.Logging;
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
        _app
        ?? throw new InvalidOperationException(
            "The fixture has not been initialized."
        );

    // Aspire distributed application services
    public IServiceProvider Services => App.Services;

    public TData GetDataContext<TData>() where TData : class =>
        Services.GetRequiredService<TData>();

    public AsyncServiceScope CreateServiceScope() =>
        Services.CreateAsyncScope();

    public HttpClient CreateClient() =>
        App.CreateHttpClient(IntegrationNames.Server);

    [Experimental("EXTEXP0001")]
    public async ValueTask InitializeAsync()
    {
        var ct = TestContext.Current.CancellationToken;
        var builder =
            await DistributedApplicationTestingBuilder
                .CreateAsync<MessageR_Server_Api>(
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

        builder.Services.AddLogging(logging =>
            {
                logging.AddConsole();
                logging.SetMinimumLevel(LogLevel.Debug);
            }
        );

        builder.Services.ConfigureHttpClientDefaults(config =>
            {
                config.RemoveAllResilienceHandlers();
            }
        );

        _postgresServerResource = builder
            .Resources
            .OfType<PostgresDatabaseResource>()
            .Single();

        builder.Services.AddDbContextFactory<MessageRDbContext>(options =>
            {
                var connectionString = _postgresServerResource
                    .ConnectionStringExpression.GetValueAsync(ct)
                    .Result;

                options.UseNpgsql(connectionString);
            }
        );

        var seederInterfaceType = typeof(IDbSeeder);

        foreach (var (contextType, seederType) in GetSeederTypes())
        {
            builder.Services.AddSingleton(contextType);
            builder.Services.AddScoped(seederInterfaceType, seederType);
        }

        _app = await builder.BuildAsync(ct);
        var notificationService =
            App.Services.GetRequiredService<ResourceNotificationService>();
        await notificationService
            .WaitForResourceHealthyAsync(
                IntegrationNames.Db,
                cancellationToken: ct
            );
        await notificationService
            .WaitForResourceHealthyAsync(
                IntegrationNames.MediaBucket,
                cancellationToken: ct
            );

        await notificationService
            .WaitForResourceHealthyAsync(
                IntegrationNames.Smtp,
                cancellationToken: ct
            );

        await notificationService.WaitForResourceAsync(
            IntegrationNames.Server,
            cancellationToken: ct
        );
        await WaitForApiHealthyAsync(ct);

        using var scope = App.Services.CreateScope();

        foreach (var seeder in scope.ServiceProvider.GetServices(
                     seederInterfaceType
                 ))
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
            .ResourceNotifications
            .WaitForResourceHealthyAsync("Client")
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
                .CurrentDomain
                .GetAssemblies()
                .SingleOrDefault(a =>
                    a.FullName == TestContext.Current.TestAssembly?.AssemblyName
                )
            ?? throw new InvalidOperationException(
                "The test assembly could not be determined."
            );

        return testAssembly
            .GetTypes()
            .Where(t =>
                t.CustomAttributes.Any(ca =>
                    ca.AttributeType == typeof(DataContextAttribute)
                )
            )
            .SelectMany(GetSeederTypesForContext);

        IEnumerable<(Type ContextType, Type SeederType)>
            GetSeederTypesForContext(Type contextType)
        {
            var seederType = typeof(DbSeeder<>).MakeGenericType(contextType);

            return testAssembly
                .GetTypes()
                .Where(t => t.IsAssignableTo(seederType))
                .Select(st => (contextType, st));
        }
    }

    private async Task WaitForApiHealthyAsync(CancellationToken ct)
    {
        using var client = CreateClient();

        while (!ct.IsCancellationRequested)
        {
            if (await client.GetAsync("/health", ct) is
                { IsSuccessStatusCode: true })
            {
                return;
            }

            await Task.Delay(500, ct);
        }
    }
}