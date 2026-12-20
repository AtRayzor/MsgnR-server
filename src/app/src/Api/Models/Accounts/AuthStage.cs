using System.Text.Json.Serialization;

namespace MessageR.Server.Api.Models.Accounts;

[JsonConverter(typeof(JsonStringEnumConverter))]
public enum AuthStage
{
    Identity,
    Password,
}