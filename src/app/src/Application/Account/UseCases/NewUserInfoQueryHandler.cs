using Mediator;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Accounts.Specs;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Account.Mappers;
using MessengeR.Server.Services.Notifications;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.UseCases;

public class NewUserInfoQueryHandler(
    IReadRepository<MessageR.Server.Core.PersistenceModels.Account> readRepository
) : IRequestHandler<NewUserInfoQueryDto, UseCaseResult<NewUserInfoQueryResponseDto>>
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

            return UseCaseResult.Success(readModel.ToDto());
        }
        catch (Exception e)
        {
            return e;
        }
    }
}
