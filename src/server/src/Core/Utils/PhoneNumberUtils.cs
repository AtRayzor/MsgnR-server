using PhoneNumbers;
using AppPhoneNumber = MessageR.Server.Core.Values.PhoneNumber;

namespace MessageR.Server.Core.Utils;

public static class PhoneNumberUtils
{
    extension(AppPhoneNumber)
    {
        public static AppPhoneNumber Parse(string input) => ParsePhoneNumber(input);
    }

    private static AppPhoneNumber ParsePhoneNumber(string input, string? defaultRegion = "US")
    {
        if (string.IsNullOrWhiteSpace(input))
        {
            throw new ArgumentException("Phone number is required.", nameof(input));
        }

        var util = PhoneNumberUtil.GetInstance();

        try
        {
            // If the number starts with '+', region can be null; otherwise, use provided default
            var region = input.TrimStart().StartsWith('+') ? null : defaultRegion ?? "US";
            var numberProto = util.Parse(input, region);

            if (!util.IsValidNumber(numberProto))
            {
                throw new ArgumentException("Invalid phone number.");
            }

            var countryCode = numberProto.CountryCode.ToString();
            var nsn = util.GetNationalSignificantNumber(numberProto).AsSpan();
            var ndcLength = util.GetLengthOfNationalDestinationCode(numberProto);
            var areaCodeSpan = ndcLength > 0 ? nsn[..ndcLength] : null;
            var subscriberNumberSpan = nsn[ndcLength..];
            var areaCode = new string(areaCodeSpan);
            var subscriberNumber = new string(subscriberNumberSpan);

            return new AppPhoneNumber(countryCode, areaCode, subscriberNumber);
        }
        catch (NumberParseException ex)
        {
            throw new ArgumentException("Invalid phone number format.", ex);
        }
    }
}
