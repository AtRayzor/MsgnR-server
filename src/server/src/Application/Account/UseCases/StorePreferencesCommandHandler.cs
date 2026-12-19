using Mediator;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.UseCases;

public class StorePreferencesCommandHandler(IUserAccountRepository repository)
    : IUseCaseCommandHandler<StorePreferencesCommandDto>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        StorePreferencesCommandDto command,
        CancellationToken cancellationToken
    )
    {
        if (await repository.GetAsync(command.AccountId) is not { } account)
        {
            return UseCaseResult.Failure("No account was fount for the give id.", statusCode: 404);
        }

        account.SetPreferences(command.EncodedData);
        await repository.StoreAsync(account);

        return UseCaseResult.Success();
    }
}
