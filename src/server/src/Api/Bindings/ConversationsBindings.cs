using System.Diagnostics;
using System.Reflection;
using System.Text.Json;
using MessageR.Server.Api.Auth;
using Microsoft.Extensions.Primitives;

namespace MessageR.Server.Api.Models.Conversations;

public partial record CreateConversationEndpointRequestModel
{
    public static async ValueTask<CreateConversationEndpointRequestModel?> BindAsync(
        HttpContext context,
        ParameterInfo _
    )
    {
        if (context.User.AccountId is not { } accountId)
        {
            return null;
        }

        var notify =
            context.Request.Query.TryGetValue("notify", out var shouldNotify)
            && shouldNotify is ["true" or "True" or "t" or "T"];

        return
            await JsonSerializer.DeserializeWebAsync<CreateConversationEndpointRequestBody>(
                context.Request.Body
            )
                is { } body
            ? new CreateConversationEndpointRequestModel(accountId, notify, body)
            : null;
    }
}
