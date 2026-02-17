using System.Reflection;
using MessageR.Server.Api.Auth;
using MessageR.Server.Api.Models.Accounts;

namespace MessageR.Server.Api.Models.Conversations;

public partial record UserConversationsEndpointQueryModel
{
    public static ValueTask<UserConversationsEndpointQueryModel?> BindAsync(
        HttpContext context,
        ParameterInfo _
    )
    {
        if (context.User.AccountId is not { } accountId)
        {
            return ValueTask.FromResult<UserConversationsEndpointQueryModel?>(null);
        }

        return ValueTask.FromResult<UserConversationsEndpointQueryModel?>(
            new UserConversationsEndpointQueryModel(accountId)
        );
    }
}
