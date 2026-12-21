using Mediator;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.UseCases;

public class SignOutRequestHandler(IUserAccountRepository repository)
    : IRequestHandler<SignOutRequestDto, UseCaseResult<Unit>>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        SignOutRequestDto request,
        CancellationToken cancellationToken
    )
    {
        if (await repository.GetAsync(request.AccountId) is not { } account)
        {
            return UseCaseResult.Failure<Unit>("User account was not found", statusCode: 404);
        }

        account.RevokeCurrentRefreshToken();
        await repository.StoreAsync(account);

        return UseCaseResult.Success(Unit.Value);
    }
}
