var builder = DistributedApplication.CreateBuilder(args);

var postgres = builder.AddPostgres("ServerPostgres");

if (builder.Environment.EnvironmentName is not "Testing")
{
    postgres.WithDataVolume();
}

var db = postgres.AddDatabase("MessageRDb", "messager-db");
var api = builder
    .AddProject<Projects.MessageR_Server_Api>("ServerApi")
    .WithExternalHttpEndpoints()
    .WithHealthCheck("ServerApiHealthCheck")
    .WithReference(db)
    .WaitFor(db);
var hub = builder
    .AddProject<Projects.MessageR_Server_Hub>("ServerHub")
    .WithExternalHttpEndpoints()
    .WithReference(db)
    .WaitFor(db);

builder
    .AddViteApp("Client", "../../client")
    .WithExternalHttpEndpoints()
    .WithHealthCheck("ServerApiHealthCheck")
    .WithPnpm()
    .WithHealthCheck("ClientHealthCheck")
    .WithReference(api)
    .WithReference(hub)
    .WaitFor(api)
    .WaitFor(hub);

builder.Build().Run();
