using Mediator;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.UseCases;

internal sealed class UpdateProfileCommandHandler(
    IUserAccountRepository repository
) : ICommandHandler<UpdateProfileDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        UpdateProfileDto command,
        CancellationToken cancellationToken
    )
    {
        if (await repository.GetAsync(command.Id) is not { } account)
        {
            return UseCaseResult.Failure<Unit>(
                "The requested account was not found.",
                statusCode: 400
            );
        }
        
        account.UpdateProfile(
            name: command.Name,
            birthdate: null,
            displayName: command.DisplayName,
            phoneNumber: command.PhoneNumber
        );

        await repository.StoreAsync(account);

        return UseCaseResult.Success(Unit.Value);
    }
}
