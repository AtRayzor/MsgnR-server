using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.Services;

public interface IUserDataService
{
    ValueTask<UseCaseResult<NewUserInfoQueryResponseDto>> FetchAsync(UserAccountId id);
}
