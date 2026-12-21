using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Services.Account;

public interface IRefreshTokenStore
{
    ValueTask StoreAsync(UserAccount userAccount);

    ValueTask<bool> VerifyTokenAsync(UserAccount userAccount);
}
