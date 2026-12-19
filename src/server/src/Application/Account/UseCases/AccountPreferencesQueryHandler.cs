using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Accounts.Specs;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.UseCases;

public class AccountPreferencesQueryHandler(
    IReadRepository<MessageR.Server.Core.PersistenceModels.Account> readRepository
) : IUseCaseQueryHandler<AccountPreferencesQueryDto, AccountPreferencesQueryResponseDto>
{
    public async ValueTask<UseCaseResult<AccountPreferencesQueryResponseDto>> Handle(
        AccountPreferencesQueryDto query,
        CancellationToken cancellationToken
    )
    {
        var spec = new AccountPreferencesQuerySpec(query.AccountId);
        if (
            await readRepository.ReadValueAsync(spec, cancellationToken)
            is not { Content: { IsEmpty: false } content }
        )
        {
            return UseCaseResult.Failure<AccountPreferencesQueryResponseDto>(
                "Account not found",
                statusCode: 404
            );
        }

        return UseCaseResult.Success(
            new AccountPreferencesQueryResponseDto(Base64EncodedData.FromJsonContent(content))
        );
    }
}
