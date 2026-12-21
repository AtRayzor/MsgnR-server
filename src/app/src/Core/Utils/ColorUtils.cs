using System.IO.Hashing;
using System.Text;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Values;

namespace MsgnR.Server.Core.Utils;

public static class ColorUtils
{
    public static string GenerateHexColor(
        string identifier,
        double saturation = 0.35,
        double lightness = 0.75
    ) => GenerateHexColorCore(identifier, saturation, lightness);

    public static string GenerateHexColor(
        Guid identifier,
        double saturation = 0.5,
        double lightness = 0.55
    ) => GenerateHexColorCore(identifier.ToBase64(), saturation, lightness);

    extension<TId>(TId typeSafeId)
        where TId : struct, ITypeSafeId<Guid>
    {
        public string GenerateHexColor(double saturation = 0.5, double lightness = 0.55) =>
            GenerateHexColorCore(typeSafeId.ToBase64(), saturation, lightness);

        public FallbackColor GenerateFallbackColor(
            double saturation = 0.5,
            double lightness = 0.55
        ) => FallbackColor.CreateValue(typeSafeId.GenerateHexColor(saturation, lightness));
    }

    private static string GenerateHexColorCore(
        ReadOnlySpan<char> identifier,
        double saturation,
        double lightness
    )
    {
        var hash = HashIdentifier(identifier);
        var hue = hash % 360.0;

        return HslToHex(hue, saturation, lightness);
    }

    private static string HslToHex(double hue, double saturation, double lightness)
    {
        var ratio = hue / 60.0;
        var chroma = (1.0 - Math.Abs(2 * lightness - 1)) * saturation;
        var x = chroma * (1.0 - Math.Abs(ratio % 2.0 - 1.0));
        var m = lightness - chroma / 2.0;
        var sector = (int)Math.Floor(ratio);

        var redBase = sector switch
        {
            0 or 5 => chroma,
            1 or 4 => x,
            _ => 0,
        };

        var greenBase = sector switch
        {
            1 or 2 => chroma,
            0 or 3 => x,
            _ => 0,
        };

        var blueBase = sector switch
        {
            3 or 4 => chroma,
            2 or 5 => x,
            _ => 0,
        };

        Span<byte> rgbBytes = stackalloc byte[3];

        rgbBytes[0] = (byte)Math.Round((redBase + m) * 255);
        rgbBytes[1] = (byte)Math.Round((greenBase + m) * 255);
        rgbBytes[2] = (byte)Math.Round((blueBase + m) * 255);

        return RgbToHex(rgbBytes);
    }

    private static string RgbToHex(ReadOnlySpan<byte> rgbBytes)
    {
        Span<char> hexColorSpan = stackalloc char[7];
        hexColorSpan[0] = '#';
        var destination = hexColorSpan[1..];
        Convert.TryToHexString(rgbBytes, destination, out _);

        return new string(hexColorSpan);
    }

    private static double HashIdentifier(ReadOnlySpan<char> identifier)
    {
        Span<byte> bytes = stackalloc byte[identifier.Length * 2];
        var read = Encoding.UTF8.GetBytes(identifier, bytes);
        bytes = bytes[..read];

        return PolynomialHash(bytes);
    }

    private static double PolynomialHash(ReadOnlySpan<byte> input)
    {
        const int multiplier = 61;
        double accumulator = 0;

        foreach (var ch in input)
        {
            accumulator = (accumulator * multiplier + ch);
        }

        return accumulator;
    }
}
