using Mediator;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Notifications;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Identity;

namespace MessengeR.Server.Services.Account.UseCases;

internal sealed class ConfirmTokenRequestHandler(
    UserManager<User> userManager,
    INotificationDispatcher<DispatchedTokenVerificationNotificationRequest> dispatcher,
    JwtService tokenService
) : IRequestHandler<ConfirmTokenRequestDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        ConfirmTokenRequestDto request,
        CancellationToken cancellationToken
    )
    {
        var requestCase = request.AsCase();

        if (await userManager.FindByEmailAsync(requestCase.Email.Value) is not { } user)
        {
            return UseCaseResult.Failure<Unit>(
                $"No user was found with the email address {requestCase.Email.Value}",
                statusCode: 400
            );
        }

        var (purpose, tokenProvider) = requestCase switch
        {
            ResetPassword => (
                UserManager<User>.ResetPasswordTokenPurpose,
                TokenOptions.DefaultProvider
            ),
            VerifyAccount => (
                UserManager<User>.ConfirmEmailTokenPurpose,
                TokenOptions.DefaultProvider
            ),
        };

        var code = Base64Encoding.ToStandardBase64(requestCase.Code);

        var kind = request switch
        {
            VerifyAccount => TokenKind.AccountVerification,
            ResetPassword => TokenKind.PasswordReset,
        };

        if (await userManager.VerifyUserTokenAsync(user, tokenProvider, purpose, code) is not true)
        {
            await dispatcher.DispatchAsync(
                new DispatchedTokenVerificationNotificationRequest(
                    requestCase.ClientId,
                    kind,
                    new TokenVerificationNotificationPayload.Failure()
                )
            );

            return UseCaseResult.Failure("The requested token is not valid", statusCode: 400);
        }

        var (token, _) = tokenService.GenerateShortLivedAccessToken(
            requestCase.Email,
            requestCase.ClientId
        );
        await dispatcher.DispatchAsync(
            new DispatchedTokenVerificationNotificationRequest(
                requestCase.ClientId,
                kind,
                new TokenVerificationNotificationPayload.Success(token.Value)
            )
        );

        return UseCaseResult.Success(Unit.Value);
    }
}
