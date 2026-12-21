using PhoneNumbers;
using PhoneNumber = MsgnR.Server.Core.Values.PhoneNumber;
using Values_PhoneNumber = MsgnR.Server.Core.Values.PhoneNumber;

namespace MsgnR.Server.Core.Utils;

public static class Formatters
{
    extension(Values_PhoneNumber phoneNumber)
    {
        public string Format() => FormatPhoneNumber(phoneNumber);

        public string? FormatOrNull() =>
            phoneNumber is { Normalized: not null } ? FormatPhoneNumber(phoneNumber) : null;
    }

    private static string FormatPhoneNumber(
        Values_PhoneNumber phoneNumber,
        string defaultRegion = "US"
    )
    {
        var util = PhoneNumberUtil.GetInstance();
        var parsedNumber = util.Parse(phoneNumber.Normalized, defaultRegion);

        return util.Format(parsedNumber, PhoneNumberFormat.NATIONAL);
    }
}
