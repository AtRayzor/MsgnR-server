using MessageR.Server.Domain;
using MessageR.Server.Domain.Accounts.Specs;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Account.Mappers;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.UseCases;

public class UpdatedUserInfoQueryHandler(
    IReadRepository<MessageR.Server.Core.PersistenceModels.Account> repository
) : IUseCaseQueryHandler<UpdatedUserInfoQueryDto, UpdatedUserInfoQueryResponseDto>
{
    public async ValueTask<UseCaseResult<UpdatedUserInfoQueryResponseDto>> Handle(
        UpdatedUserInfoQueryDto query,
        CancellationToken cancellationToken
    )
    {
        var spec = new UpdateUserProfileQuerySpec(query.AccountId);

        if (await repository.ReadAsync(spec, cancellationToken) is not { } readModel)
        {
            return UseCaseResult.Failure<UpdatedUserInfoQueryResponseDto>(
                "The requested data could not be read.",
                statusCode: 500
            );
        }

        return UseCaseResult.Success(readModel.ToDto());
    }
}
