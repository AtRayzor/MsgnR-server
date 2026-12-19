using System.Text.Json.Serialization;

namespace MessengeR.Server.Services.Notifications;

public sealed record NotificationRequest(string[] Fids, NotificationBody Body);

public closed record NotificationBody(string NotificationId);

[JsonConverter(typeof(JsonStringEnumConverter<TokenKind>))]
public enum TokenKind
{
    AccountVerification,
    PasswordReset,
}

public closed record TokenVerificationNotificationPayload
{
    public sealed record Success(string AccessToken) : TokenVerificationNotificationPayload;

    public sealed record Failure : TokenVerificationNotificationPayload;
}

public sealed record TokenVerificationNotificationBody(
    string NotificationId,
    TokenKind Kind,
    TokenVerificationNotificationPayload Payload
) : NotificationBody(NotificationId);

[JsonConverter(typeof(JsonStringEnumConverter<NotificationAccountStatus>))]
public enum NotificationAccountStatus
{
    New,
    Updated,
}

public sealed record AccountNotificationBody(
    string NotificationId,
    NotificationAccountStatus Status
) : NotificationBody(NotificationId);

[JsonConverter(typeof(JsonStringEnumConverter<ResourceAction>))]
public enum ResourceAction
{
    Create,
    Update,
    SoftDelete,
    None,
}

public sealed record SingleItemNotificationBody(
    string NotificationId,
    string ResourceName,
    string ResourceId,
    ResourceAction Action = ResourceAction.None
) : NotificationBody(NotificationId);

public sealed record MultipleItemNotificationBody(
    string NotificationId,
    string ResourceName,
    IEnumerable<string> ResourceIds
) : NotificationBody(NotificationId);
