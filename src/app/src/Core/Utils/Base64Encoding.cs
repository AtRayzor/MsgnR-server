using System.Runtime.InteropServices;
using System.Text;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Values;
using JsonContent = MsgnR.Server.Core.Values.JsonContent;
using Values_JsonContent = MsgnR.Server.Core.Values.JsonContent;

namespace MsgnR.Server.Core.Utils;

/// <summary>
/// Provides utilities to encode and decode GUIDs as compact, URL-safe Base64 strings.
/// </summary>
public static class Base64Encoding
{
    private const char ForwardSlash = '/';
    private const char Underscore = '_';
    private const char Dash = '-';
    private const char Plus = '+';

    /// <summary>
    /// Encodes a <see cref="Guid"/> to a 22-character, URL-safe Base64 string without padding.
    /// </summary>
    /// <param name="guid">The GUID to encode.</param>
    /// <returns>A 22-character URL-safe Base64 representation of the GUID.</returns>
    public static string Base64Encode(Guid guid)
    {
        Span<byte> guidBytes = stackalloc byte[16];
        Span<char> base64 = stackalloc char[24];

        MemoryMarshal.Write(guidBytes, guid);

        Convert.TryToBase64Chars(guidBytes, base64, out _);

        ToUrlSafeBase64(ref base64);

        return new string(base64[..22]);
    }

    /// <summary>
    /// Decodes a 22-character, URL-safe Base64 string into a <see cref="Guid"/>.
    /// </summary>
    /// <param name="input">The 22-character Base64 string to decode.</param>
    /// <returns>The decoded GUID.</returns>
    /// <exception cref="ArgumentException">Thrown when <paramref name="input"/> is not 22 characters long.</exception>
    public static Guid Base64Decode(ReadOnlySpan<char> input)
    {
        if (input.Length is not 22)
        {
            throw new ArgumentException(
                $"The string '${input}' cannot be a valid base 64 encoding of a 'Guid'"
                    + $"because it has a length of {input.Length}."
                    + $"The length should be 22."
            );
        }

        Span<char> base64 = stackalloc char[24];
        Span<byte> guidBytes = stackalloc byte[16];
        input.CopyTo(base64);
        ToStandardBase64(ref base64, paddingCount: 2);
        Convert.TryFromBase64Chars(base64, guidBytes, out _);

        return new Guid(guidBytes);
    }

    /// <summary>
    ///  Converts a Base64 string to URL safe format by replacing '/' with '-'
    ///  and '+' with '_'.  Any '=' are also removed.
    /// </summary>
    /// <param name="input">The Base64 string to transform.</param>
    /// <returns>Returns the transformed URL safe Base64 string.</returns>
    public static string ToUrlSafeBase64(ReadOnlySpan<char> input)
    {
        Span<char> base64 = stackalloc char[input.Length];
        input.CopyTo(base64);
        ToUrlSafeBase64(ref base64);

        return new string(base64);
    }

    /// <summary>
    ///  Converts URL safe Base64 string back to a standard Base64 string
    /// replacing '-' with '/' and '_' with '+'.
    /// </summary>
    /// <param name="input">The Base64 string to transform.</param>
    /// <returns>Returns the transformed standard URL Base64 string.</returns>
    public static string ToStandardBase64(ReadOnlySpan<char> input)
    {
        if (input.Length % 4 is not ((0 or 2 or 3) and var remainder))
        {
            throw new ArgumentException(
                $"A base 64 URL cannot cannot have a length of {input.Length}."
                    + $" Base 64 URLs cannot have a length which is one more "
                    + $"than a multiple of 4.",
                nameof(input)
            );
        }

        const int paddingMinuend = 4;
        var paddingSubtrahend = remainder is not 0 ? remainder : 4;
        var paddingCount = paddingMinuend - paddingSubtrahend;
        var base64Length = input.Length + paddingCount;

        Span<char> base64 = stackalloc char[base64Length];
        input.CopyTo(base64);
        ToStandardBase64(ref base64, paddingCount);

        return new string(base64);
    }

    private static void ToUrlSafeBase64(ref Span<char> base64)
    {
        var sliceIndex = base64.Length;

        if (base64.Length > 0 && base64[^1] is '=')
        {
            sliceIndex--;
        }

        if (base64.Length > 1 && base64[^2] is '=')
        {
            sliceIndex--;
        }

        base64 = base64[..sliceIndex];

        for (var i = 0; i < base64.Length; i++)
        {
            if (base64[i] is ForwardSlash)
            {
                base64[i] = Dash;
            }

            if (base64[i] is Plus)
            {
                base64[i] = Underscore;
            }
        }
    }

    private static void ToStandardBase64(ref Span<char> base64, int paddingCount = 0)
    {
        if (paddingCount >= base64.Length)
        {
            throw new ArgumentException(
                "The number of padding characters is required to be less "
                    + "than input string's length",
                nameof(paddingCount)
            );
        }

        if (paddingCount is not (0 or 1 or 2))
        {
            throw new ArgumentException(
                $"Invalid padding length {paddingCount}."
                    + $"There may only be 0, 1, or 2 padding characters.",
                nameof(paddingCount)
            );
        }

        var length = base64.Length - paddingCount;

        for (var i = 0; i < length; i++)
        {
            base64[i] = base64[i] switch
            {
                Dash => ForwardSlash,
                Underscore => Plus,
                _ => base64[i],
            };
        }

        var padding = base64[^paddingCount..];
        padding.Fill('=');
    }

    private static string DecodeFromStandardBase64(ReadOnlySpan<char> base64)
    {
        if (base64.IsEmpty)
        {
            return string.Empty;
        }

        const int maxStackAllocSize = 2048;
        var destinationLength = (int)Math.Floor(base64.Length * 0.75);
        var destination =
            destinationLength <= maxStackAllocSize
                ? stackalloc byte[destinationLength]
                : new byte[destinationLength];

        Convert.TryFromBase64Chars(base64, destination, out _);

        for (var i = 1; i <= destination.Length; i++)
        {
            if (destination[^i] is not 0)
            {
                return Encoding.UTF8.GetString(destination[..^(i - 1)]);
            }
        }

        return string.Empty;
    }

    private static string EncodeToStandardBase64(ReadOnlySpan<char> input)
    {
        const int maxStackAllocLength = 2048;
        var bytes =
            input.Length <= maxStackAllocLength
                ? stackalloc byte[input.Length]
                : new byte[input.Length];
        Encoding.UTF8.GetBytes(input, bytes);
        var encodedLength = (int)Math.Ceiling(input.Length * 4 / 3.0);
        encodedLength += encodedLength % 4 is var rem and not 0 ? 4 - rem : 0;

        var destination =
            encodedLength <= maxStackAllocLength / 2
                ? stackalloc char[encodedLength]
                : new char[encodedLength];

        Convert.TryToBase64Chars(bytes, destination, out _);

        return new string(destination);
    }

    private static string ToStandardBase64Padded(ReadOnlySpan<char> input)
    {
        if (input.IsEmpty)
        {
            return string.Empty;
        }

        if (input.Length % 4 is 0 or 2 or 3)
        {
            return EncodeToStandardBase64(input);
        }

        /*
         *  Pad the data with a null character when the character count is
         *  one more than a multiple of four.
         */
        const int maxStackAllocSize = 1024;
        var destinationLength = input.Length + 1;
        var destination =
            destinationLength <= maxStackAllocSize
                ? stackalloc char[destinationLength]
                : new char[destinationLength];
        input.CopyTo(destination);

        return EncodeToStandardBase64(destination);
    }

    public static TId ConvertFromBase64Id<TId>(string base64Id)
        where TId : ITypeSafeId<Guid>, new()
    {
        try
        {
            return new TId { Value = Base64Decode(base64Id) };
        }
        catch (Exception e)
        {
            var idName = typeof(TId).FullName;
            throw new InvalidOperationException(
                $"An id of type '{idName}' could not be created.",
                e
            );
        }
    }

    /// <summary>
    /// Extension methods to convert type-safe GUID-based IDs to and from URL-safe Base64 strings.
    /// </summary>
    /// <typeparam name="TId">A type-safe ID type containing a GUID value.</typeparam>
    /// <param name="id">The type-safe ID instance.</param>
    extension<TId>(TId id)
        where TId : struct, ITypeSafeId<Guid>
    {
        /// <summary>
        /// Creates a new <typeparamref name="TId"/> from a 22-character Base64 string.
        /// </summary>
        /// <param name="base64Id">The Base64-encoded identifier.</param>
        /// <returns>A new type-safe ID instance.</returns>
        public static TId FromBase64(string base64Id) => ConvertFromBase64Id<TId>(base64Id);

        public static TId? FromBase64OrNull(string? base64Id) =>
            base64Id is not null ? ConvertFromBase64Id<TId>(base64Id) : default;

        public static IEnumerable<TId> FromBase64(IEnumerable<string> base64Ids) =>
            base64Ids.Select(id => FromBase64<TId>(id));

        /// <summary>
        /// Converts the ID value to a 22-character URL-safe Base64 string.
        /// </summary>
        /// <returns>The Base64-encoded string.</returns>
        public string ToBase64() => Base64Encode(id.Value);
    }

    extension<TId>(IEnumerable<TId> ids)
        where TId : struct, ITypeSafeId<Guid>
    {
        public IEnumerable<string> ToBase64() => ids.Select(id => id.ToBase64());
    }

    /// <summary>
    /// Extension methods for <see cref="Guid"/> dealing with URL-safe Base64 conversion.
    /// </summary>
    /// <param name="guid">The GUID instance.</param>
    extension(Guid guid)
    {
        /// <summary>
        /// Converts the GUID to a 22-character URL-safe Base64 string.
        /// </summary>
        /// <returns>The Base64-encoded string.</returns>
        public string ToBase64() => Base64Encode(guid);
    }

    extension(Base64EncodedData encodedData)
    {
        public static Base64EncodedData FromData(string data) =>
            Base64EncodedData.CreateValue(ToStandardBase64Padded(data));

        public string Decode() => DecodeFromStandardBase64(encodedData.Value);

        public static Base64EncodedData FromJsonContent(Values_JsonContent content) =>
            Base64EncodedData.FromData(content.Value.Trim('"'));

        public Values_JsonContent ToJsonContent() =>
            JsonContent.CreateValue($"\"{encodedData.Decode()}\"");
    }

    /// <summary>
    /// Extension methods for <see cref="string"/> to decode URL-safe Base64 GUID strings.
    /// </summary>
    /// <param name="encoded">The encoded Base64 string.</param>
    extension(string encoded)
    {
        /// <summary>
        /// Decodes a 22-character URL-safe Base64 string into a <see cref="Guid"/>.
        /// </summary>
        /// <returns>The decoded GUID.</returns>
        public Guid FromBase64() => Base64Decode(encoded);
    }
}
