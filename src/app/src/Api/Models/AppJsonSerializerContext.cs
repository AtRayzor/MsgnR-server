using System.Text.Json;
using System.Text.Json.Serialization;
using MessageR.Server.Api.Models.Accounts;
using MessengeR.Server.Services.Notifications;

namespace MessageR.Server.Api.Models;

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
