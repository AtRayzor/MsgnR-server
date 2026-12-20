using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Notifications;

namespace MessengeR.Server.Services.Account;

public record DispatchedAccountNotificationRequest(
    AppInstallationClientId ClientId,
    NotificationAccountStatus Status
) : DispatchedNotificationRequest;
