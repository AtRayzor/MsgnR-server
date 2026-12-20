using System.Text.Json.Serialization;
using Mediator;
using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

[JsonConverter(typeof(JsonStringEnumConverter<UpdatedEmailStatus>))]
public enum UpdatedEmailStatus
{
    Verified,
    Modified,
}

public sealed record UpdateEmailVerificationStatusDto(
    AppInstallationClientId ClientId,
    Email Email,
    UpdatedEmailStatus EmailStatus
) : IRequest<UseCaseResult<Unit>>;
