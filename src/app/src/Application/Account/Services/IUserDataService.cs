using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.Services;

public interface IUserDataService
{
    ValueTask<UseCaseResult<NewUserInfoQueryResponseDto>> FetchAsync(UserAccountId id);
}
