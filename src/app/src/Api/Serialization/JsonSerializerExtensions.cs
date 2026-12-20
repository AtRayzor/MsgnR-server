// ReSharper disable once CheckNamespace
namespace System.Text.Json;

internal static class JsonSerializerExtensions
{
    extension<T>(JsonSerializer)
    {
        public static T? DeserializeWeb(string input) =>
            JsonSerializer.Deserialize<T>(input, options: JsonSerializerOptions.Web);

        public static T? DeserializeWeb(Stream input) =>
            JsonSerializer.Deserialize<T>(input, options: JsonSerializerOptions.Web);

        public static ValueTask<T?> DeserializeWebAsync(Stream input) =>
            JsonSerializer.DeserializeAsync<T?>(input, options: JsonSerializerOptions.Web);
    }
}
