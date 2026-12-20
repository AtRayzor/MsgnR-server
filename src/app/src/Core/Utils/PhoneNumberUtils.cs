using PhoneNumbers;
using AppPhoneNumber = MessageR.Server.Core.Values.PhoneNumber;

namespace MessageR.Server.Core.Utils;

public static class PhoneNumberUtils
{
    extension(AppPhoneNumber phoneNumber)
    {
        public static AppPhoneNumber Parse(string input) => ParsePhoneNumber(input);

        public static AppPhoneNumber? ParseOrNull(string? input) =>
            input is { IsEmptyOrWhiteSpace: false } ? ParsePhoneNumber(input) : null;
    }

    private static string Normalize(string raw, string defaultRegion)
    {
        if (raw.IsEmptyOrWhiteSpace)
        {
            throw new ArgumentException("Phone numbers cannot be empty.", nameof(raw));
        }

        var util = PhoneNumberUtil.GetInstance();
        var parsedNumber = util.Parse(raw, defaultRegion);

        if (!util.IsValidNumber(parsedNumber))
        {
            throw new InvalidOperationException("The submitted phone number is invalid.");
        }

        return util.Format(parsedNumber, PhoneNumberFormat.E164);
    }

    private static AppPhoneNumber ParsePhoneNumber(string input, string defaultRegion = "US")
    {
        try
        {
            return new AppPhoneNumber(Normalize(input, defaultRegion));
        }
        catch (NumberParseException ex)
        {
            throw new ArgumentException("Invalid phone number format.", ex);
        }
    }
}
