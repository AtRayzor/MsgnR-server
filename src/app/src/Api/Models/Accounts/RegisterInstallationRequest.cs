using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Accounts;

public readonly record struct RegisterInstallationRequestParams(string Fid);

public sealed record RegisterInstallationRequest(
    string AccountId,
    RegisterInstallationRequestParams Params
)
    : BindableContract<RegisterInstallationRequest>,
        IContractWithAccountId,
        IContractWithParams<RegisterInstallationRequestParams>;
