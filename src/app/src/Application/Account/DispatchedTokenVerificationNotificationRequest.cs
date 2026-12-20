using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Notifications;

namespace MessengeR.Server.Services.Account;

public sealed record DispatchedTokenVerificationNotificationRequest(
    AppInstallationClientId ClientId,
    TokenKind Kind,
    TokenVerificationNotificationPayload Payload
) : DispatchedNotificationRequest;
