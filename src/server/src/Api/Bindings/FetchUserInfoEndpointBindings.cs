using System.Reflection;
using MessageR.Server.Api.Auth;

namespace MessageR.Server.Api.Models.Accounts;

public partial record FetchUserInfoEndpointRequestModel
{
    public static ValueTask<FetchUserInfoEndpointRequestModel?> BindAsync(
        HttpContext context,
        ParameterInfo _
    )
    {
        if (context.User.AccountId is not { } accountId)
        {
            return ValueTask.FromResult<FetchUserInfoEndpointRequestModel?>(null);
        }

        return ValueTask.FromResult<FetchUserInfoEndpointRequestModel?>(
            new FetchUserInfoEndpointRequestModel(accountId)
        );
    }
}
