using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Accounts.Specs;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.UseCases;

public class AccountPreferencesQueryHandler(
    IReadRepository<Core.PersistenceModels.Account> readRepository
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
