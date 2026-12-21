using System.Text.Json;
using System.Text.Json.Serialization;
using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Services.Notifications;

namespace MsgnR.Server.Api.Models;

[JsonSourceGenerationOptions(
    JsonSerializerDefaults.Web,
    PropertyNameCaseInsensitive = true,
    InferClosedTypePolymorphism = true,
    AllowOutOfOrderMetadataProperties = true
)]
[JsonSerializable(typeof(CreateProfileCommandPayload))]
[JsonSerializable(typeof(CreateProfileCommandResponse))]
[JsonSerializable(typeof(NotificationRequest))]
public partial class AppJsonSerializerContext : JsonSerializerContext;
