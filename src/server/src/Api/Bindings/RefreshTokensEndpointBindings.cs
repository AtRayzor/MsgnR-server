using System.Reflection;
using MessageR.Server.Api.Auth;

namespace MessageR.Server.Api.Models.Accounts;

public partial record RefreshTokensEndpointRequestModel
{
    public static ValueTask<RefreshTokensEndpointRequestModel?> BindAsync(
        HttpContext context,
        ParameterInfo parameterInfo
    )
    {
        if (!context.Request.Cookies.TryGetRefreshTokenValue(out var refreshToken))
        {
            return ValueTask.FromException<RefreshTokensEndpointRequestModel?>(
                new BadHttpRequestException("User is not authorized.", statusCode: 401)
            );
        }

        return ValueTask.FromResult<RefreshTokensEndpointRequestModel?>(
            new RefreshTokensEndpointRequestModel(refreshToken)
        );
    }
}
