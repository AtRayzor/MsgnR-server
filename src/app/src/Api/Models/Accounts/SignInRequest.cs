using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Accounts;

public readonly record struct SignInParams(string InstallationId);

public closed record SignInRequestPayload
{
    public sealed record IdentityStage(string Email) : SignInRequestPayload;

    public sealed record CredentialsStage(string Email, string Password) : SignInRequestPayload;
}

public sealed record SignInRequest(SignInParams Params, SignInRequestPayload Payload)
    : BindableContract<SignInRequest>,
        IContractWithParams<SignInParams>,
        ICommandContract<SignInRequestPayload>;
