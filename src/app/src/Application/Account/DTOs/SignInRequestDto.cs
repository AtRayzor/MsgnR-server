using Mediator;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public readonly union SignInRequestDto(
    SignInRequestDto.IdentityStage,
    SignInRequestDto.CredentialsStage
) : IRequest<UseCaseResult<SignInResponseDto>>
{
    public sealed record IdentityStage(Email Email);

    public sealed record CredentialsStage(
        AppInstallationClientId ClientId,
        Email Email,
        Password Password
    );
}
