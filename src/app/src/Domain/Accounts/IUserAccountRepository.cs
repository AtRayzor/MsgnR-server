using MsgnR.Server.Core.Values;

namespace MsgnR.Server.Domain.Accounts;

public interface IUserAccountRepository : IRepository<UserAccount, UserAccountId>
{
    ValueTask<UserAccount?> GetByEmailAsync(Email email);
}
