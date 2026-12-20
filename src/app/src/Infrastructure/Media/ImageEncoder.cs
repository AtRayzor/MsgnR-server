namespace MessageR.Server.Infrastructure.Media;

internal static class ImageEncoder
{
    public static async Task<Stream> DecodeToStream(ReadOnlyMemory<char> encodedData)
    {
        var dataSpan = encodedData.Span;
        var bufferSize = (int)Math.Ceiling(dataSpan.Length * 0.75);
        Span<byte> buffer = new byte[bufferSize];
        Encode(dataSpan, ref buffer);

        var stream = new MemoryStream();
        await stream.WriteAsync(buffer.ToArray());

        return stream;
    }

    private static void Encode(ReadOnlySpan<char> data, ref Span<byte> buffer)
    {
        Convert.TryFromBase64Chars(data, buffer, out var written);
        buffer = buffer[..written];
    }
}
