using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

public sealed record NewUserInfoQuery(string AccountId, string ClientInstallationId)
    : BindableContract<NewUserInfoQuery>,
        IContractWithAccountId,
        IContractWithClientInstallationId;
