using MessageR.Server.Core.PersistenceModels;
using MessageR.Tools.TestUtils;

namespace MessageR.Server.IntegrationTests.Utils;

[DataContext]
public class AccountDataContext
{
    public List<Account> Accounts => field ??= [];

    public List<TestUser> TestUsers => field ??= [];
}
