using System.Text.RegularExpressions;
using MessageR.Server.Core.Values;
using static MessageR.Server.Core.Validation.ValidationRegexPatterns;

namespace MessageR.Server.Core.Validation;

public static partial class NameValidator
{
    extension(Name name)
    {
        public ValidationResponse Validate() => ValidateName(name);
    }

    public static ValidationResponse ValidateName(Name name) =>
        ValidateName(name.FamilyName, name.GivenName);

    public static ValidationResponse ValidateName(string familyName, string givenName)
    {
        if (!NameRegex.IsMatch(familyName) || !NameRegex.IsMatch(givenName))
        {
            return ValidationResponse.Invalid("Invalid name");
        }

        return ValidationResponse.Valid;
    }

    public static ValidationResponse ValidateName(string name)
    {
        if (!NameRegex.IsMatch(name))
        {
            return ValidationResponse.Invalid("Invalid name");
        }

        return ValidationResponse.Valid;
    }

    [GeneratedRegex(NameValidationPattern, RegexOptions.Singleline)]
    private static partial Regex NameRegex { get; }
}
