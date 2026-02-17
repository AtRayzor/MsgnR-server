using AppHost;
using AppHost.Integrations.Smtp;
using Microsoft.Extensions.Configuration;

var builder = DistributedApplication.CreateBuilder(args);

var passwordParameter = new ParameterResource(
    IntegrationNames.PostgresPassword,
    _ => "BadPass123!"
);
var passwordBuilder = builder.CreateResourceBuilder(passwordParameter);

builder.Configuration.AddUserSecrets<Program>();
var postgres = builder.AddPostgres(IntegrationNames.Postgres).WithPassword(passwordBuilder);
if (builder.Environment.EnvironmentName is not "Testing")
{
    postgres.WithDataVolume().WithPgAdmin();
}

/*#pragma warning disable ASPIRECSHARPAPPS001
builder
    .AddCSharpApp("Storage", "../../apps/MediaStorage.cs")
    .WithEnvironment("OBJECT_STORAGE_ROOT", $"{Directory.GetCurrentDirectory()}/../../objects");
#pragma warning restore ASPIRECSHARPAPPS001*/

var smtp = builder.AddMailHog(IntegrationNames.Smtp);
var db = postgres.AddDatabase(IntegrationNames.Db);

var api = builder
    .AddProject<Projects.MessageR_Server_Api>(IntegrationNames.Server)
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
    .WithHttpHealthCheck("ServerApiHealthCheck")
    .WaitFor(smtp)
    .WaitFor(db)
    .WithReference(smtp);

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
