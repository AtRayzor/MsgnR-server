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
        if (
            await signInManager.UserManager.FindByEmailAsync(request.Email.Value) is not { } user
            || await repository.GetByEmailAsync(request.Email) is not { } account
        )
        {
            return UseCaseResult.Failure<SignInResponseDto>(
                $"No user was found with the email {request.Email}",
                statusCode: 404
            );
        }

        if (
            await signInManager.CheckPasswordSignInAsync(user, request.Password.Value, true) is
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

        var (accessToken, _) = jwtService.GenerateUserAccessToken(account);
        jwtService.GenerateRefreshToken(account);
        var refreshToken =
            account.RefreshToken?.Token
            ?? throw new InvalidOperationException("The refresh token was never set.");
        await repository.StoreAsync(account);

        return UseCaseResult.Success(
            new SignInResponseDto(
                request.Email,
                accessToken,
                refreshToken,
                account.Credentials.Status,
                account.Credentials.EmailStatus,
                account.Profile?.DisplayName
            )
        );
    }
}
