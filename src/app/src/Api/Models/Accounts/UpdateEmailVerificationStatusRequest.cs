using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Models.Accounts;

public sealed record UpdateEmailVerificationStatusPayload(string Email, UpdatedEmailStatus Status);

public sealed record UpdateEmailVerificationStatusRequest(
    string ClientInstallationId,
    UpdateEmailVerificationStatusPayload Payload
)
    : BindableContract<UpdateEmailVerificationStatusRequest>,
        ICommandContract<UpdateEmailVerificationStatusPayload>,
        IContractWithClientInstallationId;
