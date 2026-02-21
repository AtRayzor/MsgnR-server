using System.Threading.Channels;
using Mediator;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Utils;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Account.Messaging;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Identity;

namespace MessengeR.Server.Services.Account.UseCases;

internal sealed class ConfirmTokenRequestHandler(
    UserManager<User> userManager,
    ChannelWriter<MessageEvent?> channelWriter
) : IRequestHandler<ConfirmTokenRequestDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        ConfirmTokenRequestDto request,
        CancellationToken cancellationToken
    )
    {
        if (await userManager.FindByEmailAsync(request.Email.Value) is not { } user)
        {
            return UseCaseResult.Failure<Unit>(
                $"No user was found with the email address {request.Email.Value}",
                statusCode: 400
            );
        }

        var (purpose, tokenProvider) = request.Kind switch
        {
            AccountEmailMessageKind.Verification => (
                UserManager<User>.ConfirmEmailTokenPurpose,
                TokenOptions.DefaultProvider
            ),
            AccountEmailMessageKind.PasswordReset => (
                UserManager<User>.ResetPasswordTokenPurpose,
                TokenOptions.DefaultProvider
            ),
            _ => (null, null),
        };

        if (purpose is null || tokenProvider is null)
        {
            //return UseCaseResult.Failure<Unit>($"Invalid email message kind.", statusCode: 404);
            await channelWriter.WriteAsync(
                new FailureEvent(
                    request.Kind,
                    "Something went wrong while trying to verify your request."
                ),
                cancellationToken
            );

            return UseCaseResult.Success(Unit.Value);
        }

        var code = Base64Encoding.ToStandardBase64(request.Code);

        if (await userManager.VerifyUserTokenAsync(user, tokenProvider, purpose, code) is not true)
        {
            await channelWriter.WriteAsync(
                new FailureEvent(request.Kind, "Verification failed."),
                cancellationToken
            );

            return UseCaseResult.Success(Unit.Value);
        }

        var response = new SuccessEvent(request.Kind);
        await channelWriter.WriteAsync(response, cancellationToken);

        return UseCaseResult.Success(Unit.Value);
    }
}
