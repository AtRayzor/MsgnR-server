using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class RefreshTokensMappers
{
    extension(RefreshTokensRequest request)
    {
        public RefreshTokensRequestDto ToDto() =>
            new(
                AppInstallationClientId.CreateValue(
                    request.Params.InstallationId
                ),
                SecurityToken.CreateValue(request.Payload.RefreshToken)
            );
    }

    extension(RefreshTokensResponse)
    {
        public static RefreshTokensResponse FromDto(
            RefreshTokensResponseDto dto
        ) =>
            new(dto.AccessToken.Value, dto.RefreshToken.Value);
    }
}