using System.Text.Json.Serialization;

namespace MsgnR.Server.Api.Models.Accounts;

[JsonConverter(typeof(JsonStringEnumConverter))]
public enum AuthStage
{
    Identity,
    Password,
}
