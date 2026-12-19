using System.Text.Json;

namespace MessageR.Server.IntegrationTests.Utils;

public static class SerializationUtils
{
    public static JsonSerializerOptions SerializerOptions =>
        field ??= new JsonSerializerOptions(JsonSerializerDefaults.Web)
        {
            InferClosedTypePolymorphism = true,
            AllowOutOfOrderMetadataProperties = true,
        };
}