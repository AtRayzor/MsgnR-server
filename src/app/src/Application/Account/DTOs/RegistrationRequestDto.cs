using Mediator;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public readonly union RegistrationRequestDto(
    RegistrationRequestDto.IdentityStage,
    RegistrationRequestDto.CredentialsStage
) : IRequest<UseCaseResult<Unit>>
{
    public sealed record IdentityStage(Email Email, SessionIdentifier SessionIdentifier);

    public sealed record CredentialsStage(
        Email Email,
        RegistrationCredentials Credentials,
        AppInstallationClientId ClientId,
        SessionIdentifier SessionIdentifier
    );
}
