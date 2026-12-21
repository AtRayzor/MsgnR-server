using Mediator;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public readonly union SendEmailMessageRequestDto(
    SendVerificationEmailMessageRequestDto,
    SendPasswordResetEmailMessageRequestDto
) : IRequest<UseCaseResult<Unit>>;

public closed record SendEmailMessageRequestDtoBase(
    AppInstallationClientId ClientId,
    Email Email,
    AccountEmailMessageKind Kind
);

public sealed record SendVerificationEmailMessageRequestDto(
    AppInstallationClientId ClientId,
    Email Email,
    AccountVerificationRequiredNotificationReason Reason,
    SessionIdentifier SessionIdentifier
) : SendEmailMessageRequestDtoBase(ClientId, Email, AccountEmailMessageKind.AccountVerification);

public sealed record SendPasswordResetEmailMessageRequestDto(
    AppInstallationClientId ClientId,
    Email Email
) : SendEmailMessageRequestDtoBase(ClientId, Email, AccountEmailMessageKind.AccountPasswordReset);
