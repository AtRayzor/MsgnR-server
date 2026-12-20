using System.Text.Json.Serialization;

namespace MessengeR.Server.Services.Account;

[JsonConverter(typeof(JsonStringEnumConverter))]
public enum AccountEmailMessageKind
{
    AccountVerification,
    AccountPasswordReset,
}
