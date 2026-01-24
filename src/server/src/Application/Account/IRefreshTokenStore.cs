using MessageR.Server.Domain.Accounts;

namespace MessengeR.Server.Services.Account;

public interface IRefreshTokenStore
{
    ValueTask StoreAsync(UserAccount userAccount);

    ValueTask<bool> VerifyTokenAsync(UserAccount userAccount);
}
