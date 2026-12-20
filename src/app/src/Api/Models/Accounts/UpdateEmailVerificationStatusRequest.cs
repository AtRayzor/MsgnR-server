using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Models.Accounts;

public sealed record UpdateEmailVerificationStatusPayload(string Email, UpdatedEmailStatus Status);

public sealed record UpdateEmailVerificationStatusRequest(
    string ClientInstallationId,
    UpdateEmailVerificationStatusPayload Payload
)
    : BindableContract<UpdateEmailVerificationStatusRequest>,
        ICommandContract<UpdateEmailVerificationStatusPayload>,
        IContractWithClientInstallationId;
