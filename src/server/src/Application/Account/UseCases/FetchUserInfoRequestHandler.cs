using Mediator;
using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Accounts.Specs;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Account.Services;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.UseCases;

public class FetchUserInfoRequestHandler(
    IReadRepository<MessageR.Server.Core.PersistenceModels.Account> readRepository
) : IRequestHandler<FetchUserInfoRequestDto, UseCaseResult<FetchUserInfoResponseDto>>
{
    public async ValueTask<UseCaseResult<FetchUserInfoResponseDto>> Handle(
        FetchUserInfoRequestDto request,
        CancellationToken cancellationToken
    )
    {
        var spec = UserInfoQuerySpec.Create(request.AccountId);

        if (await readRepository.ReadAsync(spec, cancellationToken) is not { } readModel)
        {
            return UseCaseResult.Failure<FetchUserInfoResponseDto>(
                "The requested account was not found",
                404
            );
        }

        return UseCaseResult.Success(
            new FetchUserInfoResponseDto(
                readModel.Id,
                readModel.ResourceId,
                readModel.ProfileId,
                readModel.Email,
                readModel.DisplayName,
                MapAccountStatus(readModel),
                MapEmailStatus(readModel)
            )
        );
    }

    private static EmailStatus MapEmailStatus(UserInfoReadModel readModel) =>
        readModel switch
        {
            { EmailModified: true } => EmailStatus.Modified,
            { EmailConfirmed: true } => EmailStatus.Verified,
            _ => EmailStatus.Unverified,
        };

    private AccountStatus MapAccountStatus(UserInfoReadModel readModel) =>
        readModel switch
        {
            { AccountSuspendedAt: not null } => AccountStatus.Suspended,
            { AccountActivatedAt: not null } => AccountStatus.Active,
            _ => AccountStatus.Created,
        };
}
