using Mediator;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Account.Services;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.UseCases;

public class FetchUserInfoRequestHandler(IUserDataService dataService)
    : IRequestHandler<FetchUserInfoRequestDto, UseCaseResult<FetchUserInfoResponseDto>>
{
    public async ValueTask<UseCaseResult<FetchUserInfoResponseDto>> Handle(
        FetchUserInfoRequestDto request,
        CancellationToken cancellationToken
    )
    {
        var response = await dataService.FetchAsync(request.AccountId);

        if (!response.Success)
        {
            return response.CastIfError<FetchUserInfoResponseDto>();
        }

        return UseCaseResult.Success(
            new FetchUserInfoResponseDto(
                response.Dto.AccountId,
                response.Dto.ResourceId,
                response.Dto.Email,
                response.Dto.DisplayName,
                response.Dto.AccountStatus,
                response.Dto.EmailStatus
            )
        );
    }
}
