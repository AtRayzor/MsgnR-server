using Mediator;
using MessageR.Server.Core.PersistenceModels;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Account.Messaging;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Identity;

namespace MessengeR.Server.Services.Account.UseCases;

internal class SendEmailMessageRequestHandler(
    UserManager<User> userManager,
    AccountEmailMessagesFactory factory,
    IEmailServiceFactory emailServiceFactory
) : IRequestHandler<SendEmailMessageRequestDto, UseCaseResult<Unit>>
{
    private IEmailService EmailService =>
        field ??= emailServiceFactory.Create(EmailClientKeys.AccountsClientKey);

    public async ValueTask<UseCaseResult<Unit>> Handle(
        SendEmailMessageRequestDto request,
        CancellationToken cancellationToken
    )
    {
        if (await userManager.FindByEmailAsync(request.Email.Value) is not { } user)
        {
            return UseCaseResult.Failure<Unit>(
                $"No user was found with the email {request.Email.Value}."
            );
        }

        switch (request.Kind)
        {
            case AccountEmailMessageKind.Verification:
            {
                if (await userManager.GenerateEmailConfirmationTokenAsync(user) is not { } token)
                {
                    return UseCaseResult.Failure<Unit>(
                        "The email confirmation token could not be generated."
                    );
                }

                var message = await factory.CreateEmailConfirmationMessageAsync(
                    request.Email,
                    token
                );
                await EmailService.SendAsync(message, cancellationToken);

                return UseCaseResult.Success(Unit.Value);
            }
            case AccountEmailMessageKind.PasswordReset:
            {
                if (await userManager.GeneratePasswordResetTokenAsync(user) is not { } token)
                {
                    return UseCaseResult.Failure<Unit>(
                        "The password reset token could not be generated."
                    );
                }

                var message = await factory.GeneratePasswordResetMessageAsync(request.Email, token);
                await EmailService.SendAsync(message, cancellationToken);

                return UseCaseResult.Success(Unit.Value);
            }
            default:
                return UseCaseResult.Failure<Unit>("Invalid email type.");
        }
    }
}
