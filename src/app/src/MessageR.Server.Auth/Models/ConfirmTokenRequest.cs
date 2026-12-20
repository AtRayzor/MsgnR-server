namespace MessageR.Server.Auth.Models;

public sealed partial record ConfirmTokenRequest(
    ConfirmTokenRequestParams Params,
    ConfirmTokenRequestMetadata Metadata
);

public closed record ConfirmTokenRequestParams(string ClientId, string Code, string Email)
{
    public sealed record VerifyAccount(string ClientId, string Code, string Email, string Reason)
        : ConfirmTokenRequestParams(ClientId, Code, Email);

    public sealed record ResetPassword(string ClientId, string Code, string Email)
        : ConfirmTokenRequestParams(ClientId, Code, Email);
}

public readonly record struct ConfirmTokenRequestMetadata(string SessionIdentifier);
