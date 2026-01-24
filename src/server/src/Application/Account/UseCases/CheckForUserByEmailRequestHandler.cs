using Mediator;
using MessageR.Server.Core.PersistenceModels;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Identity;

namespace MessengeR.Server.Services.Account.UseCases;

public class CheckForUserByEmailRequestHandler(UserManager<User> userManager)
    : IRequestHandler<CheckForUserByEmailRequestDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        CheckForUserByEmailRequestDto request,
        CancellationToken cancellationToken
    )
    {
        if (await userManager.FindByEmailAsync(request.Email.Value) is null)
        {
            return UseCaseResult.Failure<Unit>(
                $"No user was found with the email address {request.Email.Value}",
                statusCode: 404
            );
        }

        return UseCaseResult.Success(Unit.Value);
    }
}
