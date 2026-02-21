using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Values;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class SignInMappers
{
    extension(SignInEndpointRequestModel endpointRequestModel)
    {
        public SignInRequestDto ToDto()
        {
            if (endpointRequestModel is not { Email: { } email, Password: { } password })
            {
                throw new ArgumentException();
            }

            return new SignInRequestDto(Email.CreateValue(email), Password.CreateValue(password));
        }
    }

    extension(SignInEndpointResponseModel)
    {
        public static SignInEndpointResponseModel FromDto(
            SignInResponseDto dto,
            bool withRefreshToken = false
        )
        {
            return new SignInEndpointResponseModel(
                dto.Email.Value,
                dto.AccessToken.Value,
                dto.Status.ToString(),
                dto.EmailStatus.ToString(),
                dto.DisplayName?.Value,
                withRefreshToken ? dto.RefreshToken.Value : null
            );
        }
    }
}
