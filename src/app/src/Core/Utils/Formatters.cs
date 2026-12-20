using PhoneNumbers;
using PhoneNumber = MessageR.Server.Core.Values.PhoneNumber;

namespace MessageR.Server.Core.Utils;

public static class Formatters
{
    extension(PhoneNumber phoneNumber)
    {
        public string Format() => FormatPhoneNumber(phoneNumber);

        public string? FormatOrNull() =>
            phoneNumber is { Normalized: not null } ? FormatPhoneNumber(phoneNumber) : null;
    }

    private static string FormatPhoneNumber(PhoneNumber phoneNumber, string defaultRegion = "US")
    {
        var util = PhoneNumberUtil.GetInstance();
        var parsedNumber = util.Parse(phoneNumber.Normalized, defaultRegion);

        return util.Format(parsedNumber, PhoneNumberFormat.NATIONAL);
    }
}
