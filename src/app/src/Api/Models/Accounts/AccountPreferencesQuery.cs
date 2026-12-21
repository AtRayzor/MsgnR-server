using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Accounts;

public record AccountPreferencesQuery(string AccountId)
    : BindableContract<AccountPreferencesQuery>,
        IContractWithAccountId;
