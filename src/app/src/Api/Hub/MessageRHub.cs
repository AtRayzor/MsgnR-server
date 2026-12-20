using Microsoft.AspNetCore.SignalR;

namespace MessageR.Server.Api.Hub;

public partial class MessageRHub(IInstallationTracker tracker, ILogger<MessageRHub> logger)
    : Hub<IMessageRClient>
{
    public override Task OnConnectedAsync()
    {
        if (
            Context.GetHttpContext() is not { } httpContext
            || httpContext.Request.Headers["Client-Id"] is not [{ } clientId]
        )
        {
            LoggerMethods.LogNoClientIdFound(logger, Context.ConnectionId);

            return Task.CompletedTask;
        }

        LoggerMethods.LogNewConnection(logger, clientId, Context.ConnectionId);

        tracker.TryRemoveByInstallationId(clientId);
        tracker.TryAdd(Context.ConnectionId, clientId);

        return Task.CompletedTask;
    }

    public Task SubmitClientIdAsync(string clientId)
    {
        tracker.TryRemoveByInstallationId(clientId);
        tracker.TryAdd(Context.ConnectionId, clientId);

        return Task.CompletedTask;
    }

    public override Task OnDisconnectedAsync(Exception? exception)
    {
        var clientId = tracker.GetInstallationIdOrNull(Context.ConnectionId) ?? "UNKNOWN_CLIENT_ID";
        LoggerMethods.LogDisconnect(logger, clientId, Context.ConnectionId);
        tracker.Remove(Context.ConnectionId);

        return Task.CompletedTask;
    }
}

public static partial class LoggerMethods
{
    [LoggerMessage(
        LogLevel.Debug,
        "A new connection with id {connectionId} has been created for the client with id {clientId}."
    )]
    public static partial void LogNewConnection(
        ILogger logger,
        string clientId,
        string connectionId
    );

    [LoggerMessage(
        LogLevel.Debug,
        "A new connection with {connectionId} has been created but no client id has been provided."
    )]
    public static partial void LogNoClientIdFound(ILogger logger, string connectionId);

    [LoggerMessage(
        LogLevel.Debug,
        "Terminating connection with {connectionId} and client id {clientId}."
    )]
    public static partial void LogDisconnect(ILogger logger, string clientId, string connectionId);

    [LoggerMessage(LogLevel.Debug, "A user has requested to join the group with id {groupId}")]
    public static partial void AttachToGroupRequested(ILogger logger, string groupId);

    [LoggerMessage(LogLevel.Information, "A message was received from the client with sender Id ")]
    public static partial void MessageReceived(ILogger logger);

    [LoggerMessage(
        LogLevel.Information,
        "A message with id {messageId} has been sent to all "
            + "clients in the group with id {groupId} "
    )]
    public static partial void MessageSent(ILogger logger, string messageId, string groupId);
}
