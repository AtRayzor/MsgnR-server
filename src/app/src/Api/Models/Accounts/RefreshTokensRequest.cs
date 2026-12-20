using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

public readonly record struct RefreshTokensRequestParams(string InstallationId);

public readonly record struct RefreshTokensRequestPayload(string RefreshToken);

public sealed record RefreshTokensRequest(
    RefreshTokensRequestParams Params,
    RefreshTokensRequestPayload Payload
)
    : BindableContract<RefreshTokensRequest>,
        IContractWithParams<RefreshTokensRequestParams>,
        ICommandContract<RefreshTokensRequestPayload>;