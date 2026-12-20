using Mediator;
using MessageR.Server.Core.PersistenceModels;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Account.Messaging;
using MessengeR.Server.Services.Errors;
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
        try
        {
            SendEmailMessageRequestDtoBase messageRequest = request switch
            {
                SendPasswordResetEmailMessageRequestDto sendPasswordResetEmailMessageRequestDto =>
                    sendPasswordResetEmailMessageRequestDto,
                SendVerificationEmailMessageRequestDto sendVerificationEmailMessageRequestDto =>
                    sendVerificationEmailMessageRequestDto,
            };

            if (await userManager.FindByEmailAsync(messageRequest.Email.Value) is not { } user)
            {
                return UseCaseResult.Failure<Unit>(
                    $"No user was found with the email {messageRequest.Email.Value}."
                );
            }

            switch (messageRequest)
            {
                case SendPasswordResetEmailMessageRequestDto(var clientId, var email):
                {
                    if (await userManager.GeneratePasswordResetTokenAsync(user) is not { } token)
                    {
                        return UseCaseResult.Failure<Unit>(
                            "The password reset token could not be generated."
                        );
                    }

                    var message = await factory.GeneratePasswordResetMessageAsync(
                        email,
                        clientId,
                        token
                    );
                    await EmailService.SendAsync(message, cancellationToken);

                    return UseCaseResult.Success(Unit.Value);
                }
                case SendVerificationEmailMessageRequestDto(
                    var clientId,
                    var email,
                    var reason,
                    var sessionId
                ):
                {
                    if (
                        await userManager.GenerateEmailConfirmationTokenAsync(user) is not { } token
                    )
                    {
                        return UseCaseResult.Failure<Unit>(
                            "The email confirmation token could not be generated."
                        );
                    }

                    var message = await factory.CreateEmailConfirmationMessageAsync(
                        email,
                        clientId,
                        reason,
                        token
                    );

                    return (
                        await EmailService.SendAsync(message, cancellationToken)
                    ).ToUseCaseResult();
                }
                default:
                    return ErrorResults.ShouldNeverBeExecuted();
            }
        }
        catch (Exception e)
        {
            return e;
        }
    }
}
