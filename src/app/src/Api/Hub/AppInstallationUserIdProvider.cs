using Microsoft.AspNetCore.SignalR;
using MsgnR.Server.Api.Auth;

namespace MsgnR.Server.Api.Hub;

public class AppInstallationUserIdProvider : IUserIdProvider
{
    public string? GetUserId(HubConnectionContext connection) => connection.User.ClientId;
}
