using System.Reflection;
using MessageR.Server.Api.Auth;

// ReSharper disable once CheckNamespace
namespace MessageR.Server.Api.Models.Accounts;

public partial record SignOutEndpointRequestModel
{
    public static ValueTask<SignOutEndpointRequestModel?> BindAsync(
        HttpContext context,
        ParameterInfo _
    )
    {
        if (context.User.AccountId is not { } accountId)
        {
            return ValueTask.FromResult<SignOutEndpointRequestModel?>(null);
        }

        return ValueTask.FromResult<SignOutEndpointRequestModel?>(
            new SignOutEndpointRequestModel(accountId)
        );
    }
}
