using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

public static class RefreshTokensMappers
{
    extension(RefreshTokensRequest request)
    {
        public RefreshTokensRequestDto ToDto() =>
            new(
                AppInstallationClientId.CreateValue(request.Params.InstallationId),
                SecurityToken.CreateValue(request.Payload.RefreshToken)
            );
    }

    extension(RefreshTokensResponse)
    {
        public static RefreshTokensResponse FromDto(RefreshTokensResponseDto dto) =>
            new(dto.AccessToken.Value, dto.RefreshToken.Value);
    }
}
