using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

public readonly record struct RegisterInstallationRequestParams(
    string Fid
);

public sealed record RegisterInstallationRequest(
    string AccountId,
    RegisterInstallationRequestParams Params
) : 
    BindableContract<RegisterInstallationRequest>,
    IContractWithAccountId, 
    IContractWithParams<RegisterInstallationRequestParams>;
