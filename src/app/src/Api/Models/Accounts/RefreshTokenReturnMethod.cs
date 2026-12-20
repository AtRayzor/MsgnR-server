using System.Text.Json.Serialization;

namespace MessageR.Server.Api.Models.Accounts;

[JsonConverter(typeof(JsonStringEnumConverter))]
public enum RefreshTokenReturnMethod
{
    Cookie,
    Body,
}
