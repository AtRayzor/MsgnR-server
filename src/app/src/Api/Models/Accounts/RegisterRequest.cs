using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Accounts;

public readonly record struct RegistrationMetadata(string SessionId);

public readonly record struct RegistrationRequestParams(string ClientId);

public closed record RegistrationRequestPayload
{
    public sealed record IdentityStage(string Email) : RegistrationRequestPayload;

    public sealed record CredentialsStage(string Email, string Password, string RepeatedPassword)
        : RegistrationRequestPayload;
}

public sealed record RegistrationRequest(
    RegistrationRequestPayload Payload,
    RegistrationRequestParams Params,
    RegistrationMetadata Metadata
)
    : BindableContract<RegistrationRequest>,
        ICommandContract<RegistrationRequestPayload>,
        IWithMetadata<RegistrationMetadata>,
        IContractWithParams<RegistrationRequestParams>;
