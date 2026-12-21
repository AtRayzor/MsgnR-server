using Mediator;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Accounts.Specs;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Account.Mappers;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.UseCases;

public class NewUserInfoQueryHandler(IReadRepository<Core.PersistenceModels.Account> readRepository)
    : IRequestHandler<NewUserInfoQueryDto, UseCaseResult<NewUserInfoQueryResponseDto>>
{
    public async ValueTask<UseCaseResult<NewUserInfoQueryResponseDto>> Handle(
        NewUserInfoQueryDto query,
        CancellationToken cancellationToken
    )
    {
        try
        {
            var spec = NewUserInfoQuerySpec.Create(query.AccountId);

            if (await readRepository.ReadAsync(spec, cancellationToken) is not { } readModel)
            {
                return UseCaseResult.Failure<NewUserInfoQueryResponseDto>(
                    "The requested account was not found",
                    404
                );
            }

            return UseCaseResult.Success<NewUserInfoQueryResponseDto>(readModel.ToDto());
        }
        catch (Exception e)
        {
            return e;
        }
    }
}
