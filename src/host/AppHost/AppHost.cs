using AppHost;
using AppHost.Integrations.Smtp;
using Microsoft.Extensions.Configuration;

var builder = DistributedApplication.CreateBuilder(args);

var passwordParameter = new ParameterResource("PostgresPassword", _ => "BadPass123!");
var passwordBuilder = builder.CreateResourceBuilder(passwordParameter);

builder.Configuration.AddUserSecrets<Program>();
var postgres = builder.AddPostgres("ServerPostgres").WithPassword(passwordBuilder).WithPgAdmin();
if (builder.Environment.EnvironmentName is not "Testing")
{
    postgres.WithDataVolume();
}

/*#pragma warning disable ASPIRECSHARPAPPS001
builder
    .AddCSharpApp("Storage", "../../apps/MediaStorage.cs")
    .WithEnvironment("OBJECT_STORAGE_ROOT", $"{Directory.GetCurrentDirectory()}/../../objects");

#pragma warning restore ASPIRECSHARPAPPS001*/

var smtp = builder.AddMailHog("MessageRSmtp");
var db = postgres.AddDatabase("MessageRDb");

var api = builder
    .AddProject<Projects.MessageR_Server_Api>("ServerApi")
    .WithExternalHttpEndpoints()
    .WithHttpEndpointPort(Configurations.ServerApiPort)
    .WithEnvironment(ServerEnvironmentConfig.ConfigureEnv)
    .WithEnvironment(
        async (ctx) =>
        {
            var resource = db.Resource;
            var connection = await resource.ConnectionStringExpression.GetValueAsync(
                CancellationToken.None
            );
            ctx.EnvironmentVariables.Add(
                "ConnectionStrings__MessageRDb",
                $"{connection};Include Error Detail=true;"
            );
        }
    )
    .WithHttpHealthCheck("ServerApiHealthCheck")
    .WaitFor(smtp)
    .WaitFor(db)
    .WithReference(smtp);

//.WithReference(db);
var hub = builder
    .AddProject<Projects.MessageR_Server_Hub>("ServerHub")
    .WithExternalHttpEndpoints()
    .WithHttpEndpointPort(Configurations.ServerHubPort)
    .WithHttpHealthCheck("HubHttpCheckpoint")
    .WaitFor(db)
    .WithReference(db);

builder
    .AddViteApp("Client", "../../client")
    .WithExternalHttpEndpoints()
    .WithHttpEndpointPort(Configurations.ClientPort)
    .WithEnvironment("PORT", Configurations.ClientPort.ToString())
    .WithPnpm()
    .WithHttpHealthCheck("ClientHealthCheck")
    .WithReference(api)
    .WithReference(hub)
    .WaitFor(api);

//.WaitFor(hub);

builder.Build().Run();
