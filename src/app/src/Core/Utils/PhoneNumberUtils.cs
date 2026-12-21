using PhoneNumbers;
using AppPhoneNumber = MsgnR.Server.Core.Values.PhoneNumber;
using PhoneNumber = MsgnR.Server.Core.Values.PhoneNumber;

namespace MsgnR.Server.Core.Utils;

public static class PhoneNumberUtils
{
    extension(PhoneNumber phoneNumber)
    {
        public static PhoneNumber Parse(string input) => ParsePhoneNumber(input);

        public static PhoneNumber? ParseOrNull(string? input) =>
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

    private static PhoneNumber ParsePhoneNumber(string input, string defaultRegion = "US")
    {
        try
        {
            return new PhoneNumber(Normalize(input, defaultRegion));
        }
        catch (NumberParseException ex)
        {
            throw new ArgumentException("Invalid phone number format.", ex);
        }
    }
}
