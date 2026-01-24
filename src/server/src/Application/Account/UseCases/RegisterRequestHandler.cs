using Mediator;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;
using Microsoft.AspNetCore.Identity;

namespace MessengeR.Server.Services.Account.UseCases;

internal sealed class RegisterRequestHandler(
    UserManager<User> userManager,
    IUserAccountRepository repository
) : IRequestHandler<RegisterRequestDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        RegisterRequestDto request,
        CancellationToken cancellationToken
    )
    {
        var user = new User { UserName = request.Email.Value, Email = request.Email.Value };

        if (
            await userManager.CreateAsync(user, request.Password.Value) is
            { Succeeded: false, Errors: var errors }
        )
        {
            var errorMessage = errors.ToArray() is not [] and var errorArray
                ? string.Join(",\n", errorArray)
                : "An unknown error occured during user registration";

            return UseCaseResult.Failure<Unit>(
                new ErrorResponse(errorMessage, PublicMessage: "Registration was not successful")
            );
        }

        var account = UserAccount.New(
            new UserCredentials(
                UserCredentialsId.Create(user.Id),
                [],
                Email.CreateValue(user.Email)
            )
        );

        try
        {
            await repository.StoreAsync(account);
        }
        catch (Exception e)
        {
            await userManager.DeleteAsync(user);
            return UseCaseResult.Failure<Unit>(e.Message);
        }

        return UseCaseResult.Success(Unit.Value);
    }
}
