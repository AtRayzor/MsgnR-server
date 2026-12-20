using System.Globalization;

namespace MessageR.Server.Core.Values;

public sealed record Birthdate(DateOnly Value) : ISimpleValue<DateOnly>
{
    public static Birthdate Parse(string dateString)
    {
        var date = DateOnly.Parse(dateString, CultureInfo.CurrentCulture);

        return new Birthdate(date);
    }

    public static Birthdate? ParseOrNull(string? dateString) =>
        dateString is not null ? Parse(dateString) : null;

    public string ToDateString() => Value.ToString("MM/dd/yyyy", CultureInfo.CurrentCulture);
}
