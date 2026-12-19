using System.Text.RegularExpressions;
using MessageR.Server.Core.Values;
using static MessageR.Server.Core.Validation.ValidationRegexPatterns;

namespace MessageR.Server.Core.Validation;

public static partial class EmailValidator
{
    extension(Email email)
    {
        public ValidationResponse Validate() => ValidateEmail(email);
    }

    public static ValidationResponse ValidateEmail(Email email) => ValidateEmail(email.Value);

    public static ValidationResponse ValidateEmail(string email)
    {
        if (string.IsNullOrWhiteSpace(email))
        {
            return ValidationResponse.Invalid("Email is required");
        }

        if (EmailValidationRegex.Match(email) is { Success: false })
        {
            return ValidationResponse.Invalid("Invalid email address.");
        }

        return ValidationResponse.Valid;
    }

    [GeneratedRegex(EmailValidationPattern, RegexOptions.Singleline)]
    private static partial Regex EmailValidationRegex { get; }
}
