using System.Reflection;
using MessageR.Server.Api.Auth;

namespace MessageR.Server.Api.Models.Accounts;

public partial record RefreshTokensEndpointRequestModel
{
    public static async ValueTask<RefreshTokensEndpointRequestModel?> BindAsync(
        HttpContext context,
        ParameterInfo parameterInfo
    )
    {
        if (context.Request.Cookies.TryGetRefreshTokenValue(out var refreshToken))
        {
            return new RefreshTokensEndpointRequestModel(
                RefreshTokenReturnMethod.Cookie,
                refreshToken
            );
        }

        return await context.Request.ReadFromJsonAsync<RefreshTokensEndpointRequestModel>()
            ?? throw new BadHttpRequestException("User is not authorized.", statusCode: 401);
    }
}
