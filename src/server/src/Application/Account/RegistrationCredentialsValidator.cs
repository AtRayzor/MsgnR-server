using System.Text.RegularExpressions;
using MessageR.Server.Core;
using MessageR.Server.Core.Validation;

namespace MessengeR.Server.Services.Account;

internal static partial class RegistrationCredentialsValidator
{
    extension(RegistrationCredentials credentials)
    {
        public ValidationResponse Validate() =>
            credentials switch
            {
                PasswordCredentials passwordCredentials =>
                    ValidatePasswordCredentials(passwordCredentials)
            };
    }

    private static ValidationResponse ValidatePasswordCredentials(
        PasswordCredentials credentials
    )
    {
        if (credentials.Password != credentials.RepeatedPassword)
        {
            return ValidationResponse.Invalid("The passwords do not match");
        }

        if (!PasswordValidationRegex.IsMatch(credentials.Password))
        {
            return ValidationResponse.Invalid(
                "The password does not match the specified requirements."
            );
        }

        return ValidationResponse.Valid;
    }

    [GeneratedRegex(ValidationRegexPatterns.PasswordValidationPattern)]
    private static partial Regex PasswordValidationRegex { get; }
}