using System.Text.Json;
using MessageR.Server.Tools.EmailUtils;
using MsgnR.Server.Api.EmailMessages;
using MsgnR.Server.Api.Endpoints;
using MsgnR.Server.Api.Endpoints.Account;
using MsgnR.Server.Api.Endpoints.AddressBook;
using MsgnR.Server.Api.Endpoints.Conversations;
using MsgnR.Server.Api.ExceptionHandlers;
using MsgnR.Server.Api.Hub;
using MsgnR.Server.Api.Middleware;
using MsgnR.Server.Api.Services;
using MsgnR.Server.Api.Startup;
using MsgnR.Server.Api.Startup.Tasks;
using MsgnR.Server.Infrastructure;
using MsgnR.Server.Services;
using MsgnR.Server.Services.Account;
using AppJsonSerializerContext = MsgnR.Server.Api.Models.AppJsonSerializerContext;
using ServerErrorExceptionHandler = MsgnR.Server.Api.ExceptionHandlers.ServerErrorExceptionHandler;

const string corsPolicyName = "MessageRCorsPolicy";

var builder = WebApplication.CreateBuilder(args);

#if DEBUG
builder.AddServiceDefaults();
#endif

builder.Configuration.AddJsonFile("appsettings.json");
builder.Configuration.AddJsonFile($"appsettings.{builder.Environment.EnvironmentName}.json");

builder.Services.ConfigureHttpJsonOptions(opt =>
{
    opt.SerializerOptions.InferClosedTypePolymorphism = true;
    opt.SerializerOptions.AllowOutOfOrderMetadataProperties = true;
});

var clientUrl = builder.Configuration.GetValue<string>("ClientUrl")
    ?? throw new InvalidOperationException("The client URL is not available.");

// Framework services
builder
    .Services.AddSignalR()
    .AddJsonProtocol(opt =>
    {
        opt.PayloadSerializerOptions = new JsonSerializerOptions(JsonSerializerDefaults.Web)
        {
            InferClosedTypePolymorphism = true,
            AllowOutOfOrderMetadataProperties = true,
        };
        opt.PayloadSerializerOptions.TypeInfoResolverChain.Add(AppJsonSerializerContext.Default);
    });
builder.Services.ConfigureHttpJsonOptions(options =>
{
    options.SerializerOptions.TypeInfoResolverChain.Add(AppJsonSerializerContext.Default);
});
builder.Services.AddOpenApi();
builder.Services.AddProblemDetails();
builder.Services.AddCors(options =>
{
    options.AddPolicy(corsPolicyName, policyBuilder =>
    {
        policyBuilder.WithOrigins(clientUrl);
        policyBuilder.AllowAnyHeader();
        policyBuilder.AllowAnyMethod();
        policyBuilder.AllowCredentials();
    });
});

// Local lib services
builder.Services.AddAppAuthentication();
builder.Services.AddAppAuthorization();
builder.Services.AddDatabase();
builder.Services.AddRepositories();
builder.Services.AddUseCases();
builder.Services.AddEmailMessages();
builder.Services.AddMessageGenerator(bld =>
{
    bld.AddMessageType<VerifyAccountMessageModel, AccountVerificationMessage>();
    bld.AddMessageType<ResetPasswordMessageModel, PasswordResetMessage>();
});
builder.Services.AddDefaultTasks();
builder.Services.AddMediaServices();
builder.Services.AddApplicationServices();

// Local services
builder.Services.AddHostedService<SendEmailMessageBackgroundService>();
builder.Services.AddHostedService<MessagesNotificationBackgroundService>();
builder.Services.AddAppMiddleware();
builder.Services.AddSingleton<IUrlsProvider, UrlsProvider>();
builder.Services.AddHostedService<PreStartupService>();
builder.Services.AddExceptionHandler<BadHttpRequestExceptionHandler>();
builder.Services.AddExceptionHandler<ServerErrorExceptionHandler>();
builder.Services.AddHubSupportServices();

var app = builder.Build();

app.UseAppLogging();
app.UseExceptionHandler();
app.UseStatusCodePages();

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment())
{
    app.MapOpenApi();
    //app.MapScalarApiReference("/");
}

#if DEBUG
app.MapDefaultEndpoints();
#endif

app.UseCors(corsPolicyName);
app.UseAuthentication();
app.UseAuthorization();

app.MapHub<MessageRHub>("/hub");
var apiGroup = app.MapApiGroup();
apiGroup.MapAccountEndpoints();
apiGroup.MapAuthEndpoints();
apiGroup.MapJwtEndpoints();
apiGroup.MapContactsEndpoints();
apiGroup.MapConversationEndpoints();
apiGroup.MapMessagesEndpoints();
apiGroup.MapUtilityEndpoints();

app.Run();
