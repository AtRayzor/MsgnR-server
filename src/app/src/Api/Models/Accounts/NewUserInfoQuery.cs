using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Accounts;

public sealed record NewUserInfoQuery(string AccountId, string ClientInstallationId)
    : BindableContract<NewUserInfoQuery>,
        IContractWithAccountId,
        IContractWithClientInstallationId;
