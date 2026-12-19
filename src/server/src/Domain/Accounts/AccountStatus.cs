using MessageR.Server.Core.Accounts;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct AccountStatuses(EmailStatus EmailStatus, AccountStatus AccountStatus);

public abstract record StatusesVerificationResponse;

public sealed record StatusesVerificationSuccess(AccountStatuses UpdatedStatuses)
    : StatusesVerificationResponse;

public sealed record StatusesVerificationFailed(string ErrorMessage) : StatusesVerificationResponse;
