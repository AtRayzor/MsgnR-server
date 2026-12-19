using System.Collections.ObjectModel;
using Mediator;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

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
