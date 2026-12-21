using System.Text.Json.Serialization;

namespace MsgnR.Server.Api.Models.Accounts;

[JsonConverter(typeof(JsonStringEnumConverter))]
public enum RefreshTokenReturnMethod
{
    Cookie,
    Body,
}
