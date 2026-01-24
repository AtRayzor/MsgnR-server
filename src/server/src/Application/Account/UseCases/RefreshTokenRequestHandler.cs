using Mediator;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.UseCases;

public class RefreshTokenRequestHandler(IUserAccountRepository repository, JwtService tokenService)
    : IRequestHandler<RefreshTokensRequestDto, UseCaseResult<RefreshTokensResponseDto>>
{
    public async ValueTask<UseCaseResult<RefreshTokensResponseDto>> Handle(
        RefreshTokensRequestDto request,
        CancellationToken cancellationToken
    )
    {
        if (
            await tokenService.TryReadRefreshTokenAsync(request.RefreshToken)
            is not var (accountId, tokenId)
        )
        {
            return UseCaseResult.Failure<RefreshTokensResponseDto>(
                "Invalid refresh token.",
                statusCode: 401
            );
        }

        if (await repository.GetAsync(accountId) is not { } account)
        {
            return UseCaseResult.Failure<RefreshTokensResponseDto>(
                "The requested user was not found.",
                statusCode: 404
            );
        }

        if (!account.VerifyRefreshToken(tokenId, accountId))
        {
            return UseCaseResult.Failure<RefreshTokensResponseDto>(
                "Invalid refresh token.",
                statusCode: 401
            );
        }

        var (accessToken, _) = tokenService.GenerateUserAccessToken(account);
        tokenService.GenerateRefreshToken(account);
        await repository.StoreAsync(account);

        if (account.RefreshToken is not { } refreshToken)
        {
            throw new InvalidOperationException(
                "The refresh token was not successfully generated."
            );
        }

        return UseCaseResult.Success(new RefreshTokensResponseDto(accessToken, refreshToken.Token));
    }
}
