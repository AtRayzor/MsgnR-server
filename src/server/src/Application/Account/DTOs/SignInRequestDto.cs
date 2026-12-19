using Mediator;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public readonly union SignInRequestDto(
    SignInRequestDto.IdentityStage,
    SignInRequestDto.CredentialsStage
)
    : IRequest<UseCaseResult<SignInResponseDto>>
{
    public sealed record IdentityStage(Email Email);

    public sealed record CredentialsStage(
        AppInstallationClientId ClientId,
        Email Email,
        Password Password
    );
}