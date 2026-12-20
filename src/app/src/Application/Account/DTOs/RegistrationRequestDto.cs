using Mediator;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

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
