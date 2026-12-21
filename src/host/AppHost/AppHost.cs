using System.Threading;
using AppHost;
using AppHost.Integrations.ObjectStorage;
using Aspire.Hosting;
using Aspire.Hosting.ApplicationModel;
using Microsoft.Extensions.Configuration;
using Projects;

var builder = DistributedApplication.CreateBuilder(args);

var passwordParameter = new ParameterResource(IntegrationNames.PostgresPassword, _ =>
    "BadPass123!"
);
var passwordBuilder = builder.CreateResourceBuilder(passwordParameter);

builder.Configuration.AddUserSecrets<Program>();
var postgres = builder.AddPostgres(IntegrationNames.Postgres).WithPassword(passwordBuilder);
var objectStorage = builder.AddObjectStorage(IntegrationNames.ObjectStorage).WithConsole();

if (builder.Environment.EnvironmentName is not "Testing")
{
    postgres.WithDataVolume().WithPgAdmin();
    objectStorage.WithDataVolume();
}

/*#pragma warning disable ASPIRECSHARPAPPS001
builder
    .AddCSharpApp("Storage", "../../apps/MediaStorage.cs")
    .WithEnvironment("OBJECT_STORAGE_ROOT", $"{Directory.GetCurrentDirectory()}/../../objects");
#pragma warning restore ASPIRECSHARPAPPS001*/

var smtp = builder
    .AddMailPit(IntegrationNames.Smtp)
    .WithHttpEndpoint(port: 8025)
    .WithEndpoint(port: 1025, scheme: "smtp");

//= builder.AddMailHog(IntegrationNames.Smtp);
var db = postgres.AddDatabase(IntegrationNames.Db);
var mediaBucket = objectStorage.AddBucket(IntegrationNames.MediaBucket);

#pragma warning disable ASPIRECERTIFICATES001
var api = builder
    .AddProject<MsgnR_Server_Api>(IntegrationNames.Server)
    .WithExternalHttpEndpoints()
    .WithHttpEndpointPort(HostConfigurations.ServerApiPort)
    .WithEnvironment(ServerEnvironmentConfig.ConfigureEnv)
    .WithEnvironment(async ctx =>
    {
        var resource = db.Resource;
        var connection = await resource.ConnectionStringExpression.GetValueAsync(
            CancellationToken.None
        );
        ctx.EnvironmentVariables.Add(
            "ConnectionStrings__MessageRDb",
            $"{connection};Include Error Detail=true;"
        );
    })
    .WithoutHttpsCertificate()
    .WithHttpHealthCheck("/health")
    .WaitFor(smtp)
    .WaitFor(db)
    .WaitFor(mediaBucket)
    .WithReference(smtp)
    .WithBucketReference(mediaBucket);

builder
    .AddProject<MsgnR_Server_Auth>(IntegrationNames.Auth)
    .WithExternalHttpEndpoints()
    .WithHttpEndpointPort(3050)
    .WithEnvironment(ctx =>
    {
        ctx.EnvironmentVariables.TryAdd("ApiBaseUrl", "http://localhost:5050");
        ctx.EnvironmentVariables.TryAdd("ApiVersion", "v1");
    })
    .WaitFor(api);

builder
    .AddViteApp(IntegrationNames.Client, "../../client")
    .WithExternalHttpEndpoints()
    .WithHttpEndpointPort(HostConfigurations.ClientPort)
    .WithEnvironment("PORT", HostConfigurations.ClientPort.ToString())
    .WithPnpm()
    .WithHttpHealthCheck("ClientHealthCheck")
    .WithReference(api)
    .WaitFor(api);

builder.Build().Run();
