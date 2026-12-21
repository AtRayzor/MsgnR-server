using Mediator;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.UseCases;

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
