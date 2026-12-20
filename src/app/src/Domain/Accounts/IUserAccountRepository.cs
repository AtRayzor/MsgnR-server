using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Accounts;

public interface IUserAccountRepository : IRepository<UserAccount, UserAccountId>
{
    ValueTask<UserAccount?> GetByEmailAsync(Email email);
}
