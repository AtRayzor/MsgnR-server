using MessageR.Server.Core.Accounts;

namespace MessageR.Server.Domain.Accounts;

internal static class AccountStatusesVerifier
{
    public static StatusesVerificationResponse VerifyStatusTransition(
        AccountStatuses currentStatuses,
        AccountStatuses updatedStatuses
    )
    {
        switch (updatedStatuses)
        {
            case { AccountStatus: AccountStatus.Created, EmailStatus: EmailStatus.Unverified }:
            case { AccountStatus: AccountStatus.Created, EmailStatus: EmailStatus.Verified }
                when currentStatuses
                    is { AccountStatus: AccountStatus.Created, EmailStatus: EmailStatus.Verified }
                        or {
                            AccountStatus: AccountStatus.Created,
                            EmailStatus: EmailStatus.Unverified
                        }:
            case { AccountStatus: AccountStatus.Active, EmailStatus: EmailStatus.Verified }
                when currentStatuses
                    is { AccountStatus: AccountStatus.Active, EmailStatus: EmailStatus.Verified }
                        or {
                            AccountStatus: AccountStatus.Created,
                            EmailStatus: EmailStatus.Verified
                        }
                        or {
                            AccountStatus: AccountStatus.Active,
                            EmailStatus: EmailStatus.Modified
                        }
                        or {
                            AccountStatus: AccountStatus.Suspended,
                            EmailStatus: EmailStatus.Verified
                        }:
            case { AccountStatus: AccountStatus.Active, EmailStatus: EmailStatus.Modified }
                when currentStatuses
                    is (
                        { AccountStatus: AccountStatus.Active, EmailStatus: EmailStatus.Modified }
                        or {
                            AccountStatus: AccountStatus.Active,
                            EmailStatus: EmailStatus.Verified
                        }
                        or {
                            AccountStatus: AccountStatus.Active,
                            EmailStatus: EmailStatus.Modified
                        }
                        or {
                            AccountStatus: AccountStatus.Suspended,
                            EmailStatus: EmailStatus.Verified
                        }
                    ):
            case { AccountStatus: AccountStatus.Suspended, EmailStatus: EmailStatus.Verified }
                when currentStatuses
                    is { AccountStatus: AccountStatus.Suspended, EmailStatus: EmailStatus.Verified }
                        or {
                            AccountStatus: AccountStatus.Active,
                            EmailStatus: EmailStatus.Verified
                        }:
            case { AccountStatus: AccountStatus.Suspended, EmailStatus: EmailStatus.Modified }
                when currentStatuses
                    is { AccountStatus: AccountStatus.Suspended, EmailStatus: EmailStatus.Modified }
                        or {
                            AccountStatus: AccountStatus.Active,
                            EmailStatus: EmailStatus.Modified
                        }:
                return new StatusesVerificationSuccess(updatedStatuses);
            default:
                return new StatusesVerificationFailed("The updated statuses are invalid.");
        }
    }
}
