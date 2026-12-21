using Mediator;
using Microsoft.AspNetCore.Identity;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.UseCases;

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
