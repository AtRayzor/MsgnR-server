using System.Text.Json.Serialization;

namespace MsgnR.Server.Core.Accounts;

[JsonConverter(typeof(JsonStringEnumConverter))]
public enum AccountStatus
{
    Created,
    Active,
    Suspended,
}
