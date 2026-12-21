using System.Text.Json.Serialization;

namespace MsgnR.Server.Services.Account;

[JsonConverter(typeof(JsonStringEnumConverter))]
public enum AccountEmailMessageKind
{
    AccountVerification,
    AccountPasswordReset,
}
