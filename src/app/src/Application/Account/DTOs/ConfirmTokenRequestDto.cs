using Mediator;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public readonly union ConfirmTokenRequestDto(VerifyAccount, ResetPassword)
    : IRequest<UseCaseResult<Unit>>;

public closed record ConfirmTokenRequestDtoCase(
    AppInstallationClientId ClientId,
    string Code,
    Email Email
);

public sealed record VerifyAccount(
    AppInstallationClientId ClientId,
    string Code,
    Email Email,
    AccountVerificationRequiredNotificationReason Reason
) : ConfirmTokenRequestDtoCase(ClientId, Code, Email);

public sealed record ResetPassword(AppInstallationClientId ClientId, string Code, Email Email)
    : ConfirmTokenRequestDtoCase(ClientId, Code, Email);

internal static class ConfirmationTokenRequestExtensions
{
    extension(ConfirmTokenRequestDto dto)
    {
        public ConfirmTokenRequestDtoCase AsCase() =>
            dto switch
            {
                VerifyAccount va => va,
                ResetPassword rp => rp,
            };
    }
}
