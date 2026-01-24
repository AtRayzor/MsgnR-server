using System.Text.Json.Serialization;

namespace MessageR.Server.Core.Accounts;

[JsonConverter(typeof(JsonStringEnumConverter))]
public enum AccountStatus
{
    Created,
    Active,
    Suspended,
}
