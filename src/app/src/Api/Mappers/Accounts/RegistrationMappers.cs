using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Account;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

public static class RegistrationMappers
{
    extension(RegistrationRequest endpointModel)
    {
        public RegistrationRequestDto ToDto() =>
            endpointModel.Payload switch
            {
                RegistrationRequestPayload.IdentityStage identityStage =>
                    new RegistrationRequestDto.IdentityStage(
                        Email.CreateValue(identityStage.Email),
                        SessionIdentifier.CreateValue(endpointModel.Metadata.SessionId)
                    ),
                RegistrationRequestPayload.CredentialsStage passwordStage =>
                    new RegistrationRequestDto.CredentialsStage(
                        Email.CreateValue(passwordStage.Email),
                        new PasswordCredentials(
                            passwordStage.Password,
                            passwordStage.RepeatedPassword
                        ),
                        AppInstallationClientId.CreateValue(endpointModel.Params.ClientId),
                        SessionIdentifier.CreateValue(endpointModel.Metadata.SessionId)
                    ),
            };
    }
}
