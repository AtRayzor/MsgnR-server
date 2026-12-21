using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

public static class SignInMappers
{
    extension(SignInRequest request)
    {
        public SignInRequestDto ToDto() =>
            request.Payload switch
            {
                SignInRequestPayload.IdentityStage identityStage =>
                    new SignInRequestDto.IdentityStage(Email.CreateValue(identityStage.Email)),
                SignInRequestPayload.CredentialsStage passwordStage =>
                    new SignInRequestDto.CredentialsStage(
                        AppInstallationClientId.CreateValue(request.Params.InstallationId),
                        Email.CreateValue(passwordStage.Email),
                        Password.CreateValue(passwordStage.Password)
                    ),
            };
    }

    extension(SignInResponseDto dto)
    {
        public IResult ToResult() =>
            dto switch
            {
                SignInResponseDto.IdentityResult => Results.Accepted(),
                SignInResponseDto.CredentialsResult credentialsResult => Results.Ok(
                    new SignInResponse(
                        credentialsResult.AccessToken.Value,
                        credentialsResult.RefreshToken.Value
                    )
                ),
            };
    }
}
