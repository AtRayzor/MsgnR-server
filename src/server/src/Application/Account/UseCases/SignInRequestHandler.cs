using Mediator;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Identity;

namespace MessengeR.Server.Services.Account.UseCases;

internal sealed class SignInRequestHandler(
    SignInManager<User> signInManager,
    IUserAccountRepository repository,
    JwtService jwtService
) : IRequestHandler<SignInRequestDto, UseCaseResult<SignInResponseDto>>
{
    public async ValueTask<UseCaseResult<SignInResponseDto>> Handle(
        SignInRequestDto request,
        CancellationToken cancellationToken
    )
    {
        return request switch
        {
            SignInRequestDto.IdentityStage identityStage => await HandleIdentityStage(
                identityStage
            ),
            SignInRequestDto.CredentialsStage credentialsStage => await HandleCredentialsStage(
                credentialsStage
            ),
        };
    }

    private async ValueTask<UseCaseResult<SignInResponseDto>> HandleIdentityStage(
        SignInRequestDto.IdentityStage identityStage
    )
    {
        if (await repository.GetByEmailAsync(identityStage.Email) is null)
        {
            return UseCaseResult.Failure<SignInResponseDto>(
                $"No account found with the email address {identityStage.Email}"
            );
        }

        return UseCaseResult.Success<SignInResponseDto>(
            SignInResponseDto.IdentityResult.Instance,
            statusCode: 202
        );
    }

    private async ValueTask<UseCaseResult<SignInResponseDto>> HandleCredentialsStage(
        SignInRequestDto.CredentialsStage credentialsStage
    )
    {
        try
        {
            var email = credentialsStage.Email;

            if (
                await signInManager.UserManager.FindByEmailAsync(email.Value) is not { } user
                || await repository.GetByEmailAsync(email) is not { } account
            )
            {
                return UseCaseResult.Failure<SignInResponseDto>(
                    $"No user was found with the email {email.Value}",
                    statusCode: 404
                );
            }

            if (
                await signInManager.CheckPasswordSignInAsync(
                    user,
                    credentialsStage.Password.Value,
                    true
                ) is
                { Succeeded: false, IsLockedOut: var isLockedOut }
            )
            {
                if (isLockedOut)
                {
                    return UseCaseResult.Failure<SignInResponseDto>(
                        "Too many login attempts.",
                        statusCode: 429
                    );
                }

                return UseCaseResult.Failure<SignInResponseDto>(
                    "Invalid email or password.",
                    statusCode: 401
                );
            }

            var (accessToken, _) = jwtService.GenerateUserAccessToken(
                account,
                credentialsStage.ClientId
            );
            jwtService.GenerateRefreshToken(account);

            if (account.RefreshToken is not { } refreshToken)
            {
                return UseCaseResult.Failure<SignInResponseDto>(
                    "The refresh token was never set.",
                    statusCode: 500
                );
            }

            await repository.StoreAsync(account);

            return UseCaseResult.Success<SignInResponseDto>(
                new SignInResponseDto.CredentialsResult(accessToken, refreshToken.Token)
            );
        }
        catch (Exception e)
        {
            return e;
        }
    }
}
