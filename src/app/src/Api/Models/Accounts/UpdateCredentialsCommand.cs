using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Accounts;

public sealed record UpdateCredentialsCommandPayload(
    string Email,
    string Password,
    string RepeatedPassword
);

public sealed record UpdateCredentialsCommand(
    string UserId,
    UpdateCredentialsCommandPayload Payload
)
    : BindableContract<UpdateCredentialsCommand>,
        IContractWithUserId,
        ICommandContract<UpdateCredentialsCommandPayload>;
