using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

public readonly record struct RegistrationMetadata(string SessionId);


public readonly record struct RegistrationRequestParams(string ClientId);


public closed record RegistrationRequestPayload
{
    public sealed record IdentityStage(string Email)
        : RegistrationRequestPayload;

    public sealed record CredentialsStage(
        string Email,
        string Password,
        string RepeatedPassword
    ) : RegistrationRequestPayload;
}

public sealed record RegistrationRequest(
    RegistrationRequestPayload Payload,
    RegistrationRequestParams Params,
    RegistrationMetadata Metadata
)
    : BindableContract<RegistrationRequest>,
        ICommandContract<RegistrationRequestPayload>,
        IWithMetadata<RegistrationMetadata>, IContractWithParams<RegistrationRequestParams>;
