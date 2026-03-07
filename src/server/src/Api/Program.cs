using System.Text.Json;
using MessageR.Server.Api.EmailMessages;
using MessageR.Server.Api.Endpoints;
using MessageR.Server.Api.Endpoints.Account;
using MessageR.Server.Api.Endpoints.AddressBook;
using MessageR.Server.Api.Endpoints.Conversations;
using MessageR.Server.Api.ExceptionHandlers;
using MessageR.Server.Api.Hub;
using MessageR.Server.Api.Messages;
using MessageR.Server.Api.Middleware;
using MessageR.Server.Api.Models;
using MessageR.Server.Api.Services;
using MessageR.Server.Api.Startup;
using MessageR.Server.Infrastructure;
using MessageR.Server.Startup;
using MessageR.Server.Tools.EmailUtils;
using MessengeR.Server.Services;
using MessengeR.Server.Services.Account;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Scalar.AspNetCore;

const string corsPolicyName = "MessageRCorsPolicy";

var builder = WebApplication.CreateBuilder(args);

#if DEBUG
builder.AddServiceDefaults();
#endif

var clientUrl =
    builder.Configuration.GetValue<string>("ClientUrl")
    ?? throw new InvalidOperationException("The client URL is not available.");

// Framework services
builder.Services.ConfigureHttpJsonOptions(options =>
{
    options.SerializerOptions.TypeInfoResolverChain.Add(AppJsonSerializerContext.Default);
});
builder.Services.AddOpenApi();
builder.Services.AddProblemDetails();
builder.Services.AddCors(options =>
{
    options.AddPolicy(
        corsPolicyName,
        policyBuilder =>
        {
            policyBuilder.WithOrigins(clientUrl);
            policyBuilder.AllowAnyHeader();
            policyBuilder.AllowAnyMethod();
            policyBuilder.AllowCredentials();
        }
    );
});
builder.Services.AddSignalR();

// Local lib services
builder.Services.AddAppAuthentication();
builder.Services.AddAppAuthorization();
builder.Services.AddDatabase();
builder.Services.AddDomainRepositories();
builder.Services.AddUseCases();
builder.Services.AddEmailMessages(config =>
{
    config.AddEmailClientService(EmailClientKeys.AccountsClientKey);
});
builder.Services.AddMessageGenerator(bld =>
{
    bld.AddMessageType<VerifyAccountMessageModel, AccountVerificationMessage>();
    bld.AddMessageType<ResetPasswordMessageModel, PasswordResetMessage>();
});
builder.Services.AddDefaultTasks();

// Local services
builder.Services.AddAppMiddleware();
builder.Services.AddSingleton<IBaseUrlProvider, BaseUrlProvider>();
builder.Services.AddHostedService<PreStartupService>();
builder.Services.AddExceptionHandler<BadHttpRequestExceptionHandler>();
builder.Services.AddExceptionHandler<ServerErrorExceptionHandler>();
builder.Services.AddSingleton<IConnectionTracker, InMemoryConnectionTracker>();
builder.Services.AddSingleton<IGroupTracker, InMemoryGroupTracker>();
builder.Services.AddSingleton<NotificationService>();

var app = builder.Build();

app.UseAppLogging();
app.UseExceptionHandler();
app.UseStatusCodePages();

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment())
{
    app.MapOpenApi();
    app.MapScalarApiReference("/");
}

app.UseCors(corsPolicyName);
app.UseAuthentication();
app.UseAuthorization();
app.MapHub<MessageRHub>("/hub").RequireAuthorization();
app.ApiEndpoints.MapAuthEndpoints();
app.ApiEndpoints.MapConversationEndpoints();
app.ApiEndpoints.MapContactsEndpoints();

app.Run();
