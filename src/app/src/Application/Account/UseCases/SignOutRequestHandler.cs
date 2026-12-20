using Mediator;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.UseCases;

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
