
using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

public record AccountPreferencesQuery(string AccountId) : 
    BindableContract<AccountPreferencesQuery>, IContractWithAccountId;
