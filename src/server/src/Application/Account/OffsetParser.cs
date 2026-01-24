using System.Text.RegularExpressions;

namespace MessengeR.Server.Services.Account;

internal static partial class OffsetParser
{
    public static TimeSpan Parse(string input)
    {
        if (
            RegexDefinitions.ExpirationRegex.Match(input) is not { Groups: { Count: > 0 } groups }
            || groups["value"] is not { Value: var offsetValueString }
            || groups["unit"] is not { Value: var offsetUnits }
        )
        {
            throw new InvalidOperationException();
        }

        var offsetValue = int.Parse(offsetValueString);

        return offsetUnits switch
        {
            "days" or "day" => TimeSpan.FromDays(offsetValue),
            "hr" or "hour" or "hours" => TimeSpan.FromHours(offsetValue),
            "min" or "minute" or "minutes" => TimeSpan.FromMinutes(offsetValue),
            _ => throw new ArgumentOutOfRangeException(nameof(input)),
        };
    }

    private static partial class RegexDefinitions
    {
        [GeneratedRegex(
            @"^\s*(?<value>\d+)\s*(?<unit>day|days|hr|hour|hours|min|minute|minutes)\s*$",
            RegexOptions.Singleline
        )]
        public static partial Regex ExpirationRegex { get; }
    }
}
