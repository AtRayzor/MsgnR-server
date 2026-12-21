using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Accounts.Specs;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Account.Mappers;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.UseCases;

public class UpdatedUserInfoQueryHandler(IReadRepository<Core.PersistenceModels.Account> repository)
    : IUseCaseQueryHandler<UpdatedUserInfoQueryDto, UpdatedUserInfoQueryResponseDto>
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

        return UseCaseResult.Success<UpdatedUserInfoQueryResponseDto>(readModel.ToDto());
    }
}
