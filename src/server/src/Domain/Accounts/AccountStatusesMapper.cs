using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.PersistenceModels.Facets;

namespace MessageR.Server.Domain.Accounts;

public static class AccountStatusesMapper
{
    extension(IAccountStatusesFacet accountStatusFacet)
    {
        public AccountStatuses GetStatuses() => MapToAccountStatuses(accountStatusFacet);
    }

    extension<E>(E emailStatusFacet)
        where E : class, IMutableEmailStatusFacet
    {
        public void ApplyEmailStatus(AccountStatuses accountStatuses) =>
            ApplyEmailStatusToFacet(emailStatusFacet, accountStatuses);
    }

    extension<A>(A emailStatusFacet)
        where A : class, IMutableAccountStatusFacet
    {
        public void ApplyAccountStatus(AccountStatuses accountStatuses) =>
            ApplyAccountStatusToFacet(emailStatusFacet, accountStatuses);
    }

    private static AccountStatuses MapToAccountStatuses(IAccountStatusesFacet accountStatusFacet)
    {
        return new AccountStatuses(
            CreateEmailStatus(accountStatusFacet.EmailConfirmed, accountStatusFacet.EmailModified),
            CreateAccountStatus(accountStatusFacet.ActivatedAt, accountStatusFacet.SuspendedAt)
        );
    }

    private static AccountStatus CreateAccountStatus(
        DateTimeOffset? accountActivatedAt,
        DateTimeOffset? accountSuspendedAt
    ) =>
        (accountActivatedAt, accountSuspendedAt) switch
        {
            (null, null) => AccountStatus.Created,
            (_, not null) => AccountStatus.Suspended,
            (not null, null) => AccountStatus.Active,
        };

    private static EmailStatus CreateEmailStatus(bool emailConfirmed, bool emailModified) =>
        (emailConfirmed, emailModified) switch
        {
            (false, false) => EmailStatus.Unverified,
            (_, true) => EmailStatus.Modified,
            (true, false) => EmailStatus.Verified,
        };

    private static void ApplyEmailStatusToFacet<E>(
        E emailStatusFacet,
        AccountStatuses accountStatuses
    )
        where E : class, IMutableEmailStatusFacet
    {
        switch (accountStatuses)
        {
            case { EmailStatus: EmailStatus.Unverified }:
                emailStatusFacet.EmailModified = false;
                emailStatusFacet.EmailConfirmed = false;
                break;
            case { EmailStatus: EmailStatus.Modified }:
                emailStatusFacet.EmailModified = true;
                break;
            case { EmailStatus: EmailStatus.Verified }:
                emailStatusFacet.EmailModified = true;
                emailStatusFacet.EmailModified = false;
                break;
            default:
                throw new ArgumentOutOfRangeException(nameof(accountStatuses));
        }
    }

    private static void ApplyAccountStatusToFacet<A>(
        A accountStatusFacet,
        AccountStatuses accountStatuses
    )
        where A : class, IMutableAccountStatusFacet
    {
        switch (accountStatuses)
        {
            case { AccountStatus: AccountStatus.Created }:
                accountStatusFacet.ActivatedAt = null;
                accountStatusFacet.SuspendedAt = null;
                break;
            case { AccountStatus: AccountStatus.Active }:
                accountStatusFacet.ActivatedAt ??= DateTimeOffset.UtcNow;
                accountStatusFacet.SuspendedAt = null;
                break;
            case { AccountStatus: AccountStatus.Suspended }:
                accountStatusFacet.SuspendedAt ??= DateTimeOffset.UtcNow;
                break;
            default:
                throw new ArgumentOutOfRangeException(nameof(accountStatuses));
        }
    }
}
