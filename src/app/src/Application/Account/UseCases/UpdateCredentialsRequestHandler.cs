using Mediator;
using Microsoft.AspNetCore.Identity;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Validation;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.UseCases;

internal sealed class UpdateCredentialsRequestHandler(UserManager<User> userManager)
    : IRequestHandler<UpdateCredentialsRequestDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        UpdateCredentialsRequestDto request,
        CancellationToken cancellationToken
    )
    {
        if (await userManager.FindByIdAsync(request.CredentialsId.Value.ToString()) is not { } user)
        {
            return UseCaseResult.Failure<Unit>("The requested user was not found", statusCode: 404);
        }

        if (
            request is
            {
                Password.Value: { } password,
                RepeatedPassword.Value: { } repeatedPassword,
                Email: null
            }
        )
        {
            // TODO: Validate passwords
            var resetToken = await userManager.GeneratePasswordResetTokenAsync(user);

            // TODO: Handle user manager errors
            await userManager.ResetPasswordAsync(user, resetToken, password);

            return UseCaseResult.Success(Unit.Value);
        }

        if (
            request
            is not { Email: { Value: not null } email, Password: null, RepeatedPassword: null }
        )
        {
            return UseCaseResult.Failure<Unit>("Bad request.", statusCode: 400);
        }

        if (email.Validate() is { IsValid: false, Message: { } validationError })
        {
            return UseCaseResult.Failure<Unit>(validationError, statusCode: 400);
        }

        // TODO: Handle user manager errors
        await userManager.SetEmailAsync(user, email.Value);

        return UseCaseResult.Success(Unit.Value);
    }
}
