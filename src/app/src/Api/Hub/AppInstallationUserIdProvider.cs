using MessageR.Server.Api.Auth;
using Microsoft.AspNetCore.SignalR;

namespace MessageR.Server.Api.Hub;

public class AppInstallationUserIdProvider : IUserIdProvider
{
    public string? GetUserId(HubConnectionContext connection) =>
        connection.User.ClientId;
}