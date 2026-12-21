using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Notifications;

namespace MsgnR.Server.Services.Account;

public sealed record DispatchedTokenVerificationNotificationRequest(
    AppInstallationClientId ClientId,
    TokenKind Kind,
    TokenVerificationNotificationPayload Payload
) : DispatchedNotificationRequest;
