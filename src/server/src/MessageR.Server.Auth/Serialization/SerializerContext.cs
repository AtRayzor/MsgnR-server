using System.Text.Json;
using System.Text.Json.Serialization;
using MessageR.Server.Auth.Models;

namespace MessageR.Server.Auth.Serialization;

[JsonSourceGenerationOptions(
    JsonSerializerDefaults.Web,
    InferClosedTypePolymorphism = true,
    AllowOutOfOrderMetadataProperties = true
)]
[JsonSerializable(typeof(ConfirmTokenRequest))]
public partial class SerializerContext : JsonSerializerContext;
