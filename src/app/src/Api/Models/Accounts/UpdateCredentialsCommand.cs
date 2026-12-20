using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Accounts;

public sealed record UpdateCredentialsCommandPayload(
    string Email,
    string Password,
    string RepeatedPassword
);

public sealed record UpdateCredentialsCommand(
    string UserId,
    UpdateCredentialsCommandPayload Payload
)
    : BindableContract<UpdateCredentialsCommand>, IContractWithUserId,
        ICommandContract<UpdateCredentialsCommandPayload>;