using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Notifications;

namespace MsgnR.Server.Services.Account;

public record DispatchedAccountNotificationRequest(
    AppInstallationClientId ClientId,
    NotificationAccountStatus Status
) : DispatchedNotificationRequest;
