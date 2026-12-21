using Mediator;
using Microsoft.AspNetCore.Identity;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Validation;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Account.Messaging;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.UseCases;

internal sealed class RegistrationRequestHandler(
    UserManager<User> userManager,
    IUserAccountRepository repository,
    SendEmailMessageRequestDispatcher dispatcher
) : IRequestHandler<RegistrationRequestDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        RegistrationRequestDto request,
        CancellationToken cancellationToken
    )
    {
        return request switch
        {
            RegistrationRequestDto.IdentityStage identityStage => await HandleIdentityStage(
                identityStage
            ),
            RegistrationRequestDto.CredentialsStage credentialsStage =>
                await HandleCredentialsStage(credentialsStage),
        };
    }

    private async ValueTask<UseCaseResult<Unit>> HandleIdentityStage(
        RegistrationRequestDto.IdentityStage identityStage
    )
    {
        var email = identityStage.Email;

        if (email.Validate() is { IsValid: false, Message: { } message })
        {
            return UseCaseResult.Failure(message: message);
        }

        try
        {
            if (await repository.GetByEmailAsync(email) is not null)
            {
                return UseCaseResult.Failure(
                    $"An account already exists with the address {email.Value}"
                );
            }

            return UseCaseResult.Success(statusCode: 202);
        }
        catch (Exception e)
        {
            return UseCaseResult.Failure(e.Message, statusCode: 500);
        }
    }

    private async ValueTask<UseCaseResult<Unit>> HandleCredentialsStage(
        RegistrationRequestDto.CredentialsStage credentialsStage
    )
    {
        if (credentialsStage.Credentials.Validate() is { IsValid: false, Message: { } message })
        {
            return UseCaseResult.Failure(message);
        }

        var user = new User
        {
            Email = credentialsStage.Email.Value,
            UserName = credentialsStage.Email.Value,
        };

        try
        {
            var registerResult = credentialsStage.Credentials switch
            {
                PasswordCredentials passwordCredentials => await RegisterWithPassword(
                    user,
                    passwordCredentials
                ),
            };

            if (registerResult is FailureResult failureResult)
            {
                return failureResult;
            }
        }
        catch (Exception e)
        {
            return UseCaseResult.Failure(e.Message, statusCode: 500);
        }

        var account = UserAccount.New(credentialsStage.Email, user.Id);

        try
        {
            await repository.StoreAsync(account);
            await dispatcher.DispatchAsync(
                new SendVerificationEmailMessageRequestDto(
                    credentialsStage.ClientId,
                    account.Credentials.Email,
                    AccountVerificationRequiredNotificationReason.NeverVerified,
                    credentialsStage.SessionIdentifier
                )
            );
        }
        catch (Exception e)
        {
            await userManager.DeleteAsync(user);
            return UseCaseResult.Failure(e.Message);
        }

        return UseCaseResult.Success();
    }

    private async ValueTask<UseCaseResult<Unit>> RegisterWithPassword(
        User user,
        PasswordCredentials credentials
    )
    {
        if (
            await userManager.CreateAsync(user, credentials.Password) is
            { Succeeded: false, Errors: var errors }
        )
        {
            return UseCaseResult.Failure(string.Join(", ", errors), statusCode: 400);
        }

        return UseCaseResult.Success();
    }
}
