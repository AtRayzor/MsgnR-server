using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Notifications;

namespace MessengeR.Server.Services.Account;

public enum AccountVerificationRequiredNotificationReason
{
    NeverVerified,
    Modified,
}
