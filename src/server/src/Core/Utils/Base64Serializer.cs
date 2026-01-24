using System.Text.Json;

namespace MessageR.Server.Core.Utils;

/// <summary>
///  Provides functionality to serialize objects into Base64
///  encoded JSON strings and to deserialize the encoded strings to objects.
/// </summary>
public class Base64Serializer
{
    /// <summary>
    /// Serializes objects into Base64 encoded JSON strings.
    /// </summary>
    /// <param name="value">The object or value to serialize.</param>
    /// <returns>A base 64 encoded serialized JSON string.</returns>
    public static string Serialize(object? value)
    {
        Span<byte> jsonSerializedBytes = JsonSerializer.SerializeToUtf8Bytes(value);

        return Convert.ToBase64String(jsonSerializedBytes);
    }

    /// <summary>
    ///  Deserializes objects from Base64 encoded JSON strings.
    /// </summary>
    /// <param name="base64EncodedJson">
    /// A Base64 encoded JSON string.
    /// </param>
    /// <typeparam name="T">The target type to deserialize the string to.</typeparam>
    /// <returns>The deserialized object or null, if deserialization fails.</returns>
    public static T? Deserialize<T>(string base64EncodedJson)
    {
        var jsonBytes = Convert.FromBase64String(base64EncodedJson);

        return JsonSerializer.Deserialize<T>(jsonBytes);
    }
}
