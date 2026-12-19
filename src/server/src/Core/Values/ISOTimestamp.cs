namespace MessageR.Server.Core.Values;

public readonly record struct IsoTimestamp(string Value)
{
    public static IsoTimestamp FromDateTime(DateTime dateTime) => new(dateTime.ToString("O"));

    public static IsoTimestamp FromDateOnly(DateOnly dateOnly) => new(dateOnly.ToString("O"));

    public DateTimeOffset ToDateTimeOffset() => DateTimeOffset.Parse(Value);
}
