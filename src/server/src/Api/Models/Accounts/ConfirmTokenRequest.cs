using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

public sealed record ConfirmTokenRequest(
    ConfirmTokenRequestParams Params,
    ConfirmTokenRequestMetadata Metadata
) : BindableContract<ConfirmTokenRequest>;

public closed record ConfirmTokenRequestParams(string ClientId, string Code, string Email)
{
    public sealed record VerifyAccount(string ClientId, string Code, string Email, string Reason)
        : ConfirmTokenRequestParams(ClientId, Code, Email);

    public sealed record ResetPassword(string ClientId, string Code, string Email)
        : ConfirmTokenRequestParams(ClientId, Code, Email);
}

public readonly record struct ConfirmTokenRequestMetadata(string SessionIdentifier);
