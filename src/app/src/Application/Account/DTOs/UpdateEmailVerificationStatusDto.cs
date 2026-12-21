using System.Text.Json.Serialization;
using Mediator;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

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
