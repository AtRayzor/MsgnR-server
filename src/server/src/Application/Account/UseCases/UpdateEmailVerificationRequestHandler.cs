using Mediator;
using MessageR.Server.Core.PersistenceModels;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Identity;

namespace MessengeR.Server.Services.Account.UseCases;

internal sealed class UpdateEmailVerificationRequestHandler(UserManager<User> userManager)
    : IRequestHandler<UpdateEmailVarificationRequestDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        UpdateEmailVarificationRequestDto request,
        CancellationToken cancellationToken
    )
    {
        if (await userManager.FindByEmailAsync(request.Email.Value) is not { } user)
        {
            return UseCaseResult.Failure<Unit>("The requested user was not found");
        }

        user.EmailConfirmed = true;

        return await userManager.UpdateAsync(user) is { Succeeded: true }
            ? UseCaseResult.Success(Unit.Value)
            : UseCaseResult.Failure<Unit>(
                "Failed to update the user's email confirmation status.",
                statusCode: 500
            );
    }
}
