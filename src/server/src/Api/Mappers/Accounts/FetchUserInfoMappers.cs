using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class FetchUserInfoMappers
{
    extension(FetchUserInfoEndpointResponseModel)
    {
        public static FetchUserInfoEndpointResponseModel FromDto(FetchUserInfoResponseDto dto)
        {
            return new FetchUserInfoEndpointResponseModel(
                dto.AccountId.ToBase64(),
                dto.ResourceId.ToBase64(),
                dto.ProfileId?.ToBase64(),
                dto.Email.Value,
                dto.DisplayName?.Value,
                dto.AccountStatus,
                dto.EmailStatus
            );
        }
    }
}
