using System.Diagnostics.CodeAnalysis;

namespace MessageR.Server.Core.Validation;

public static class ValidationRegexPatterns
{
    /// <summary>
    /// Regular expression used to validate user names.
    /// </summary>
    /// <remarks>
    /// Ensures a name begins with an uppercase ASCII letter followed by lowercase ASCII letters,
    /// or is a single Unicode letter, and enforces a maximum length of 64 characters.
    /// </remarks>
    [StringSyntax("Regex")]
    public const string NameValidationPattern = @"^(?:[A-Z][a-z]|\p{L}$)(?<!.{65})";

    /// <summary>
    /// Regular expression used to validate email addresses for users.
    /// </summary>
    /// <remarks>
    /// RFC 5322-inspired constraints: local-part up to 64 characters, domain up to 255 characters,
    /// and overall address up to 320 characters. Supports Unicode letters/digits in local and domain parts,
    /// IPv4 domains, and optionally a port suffix.
    /// </remarks>
    public const string EmailValidationPattern =
        @"^(?:(?<local>(?:[\w!#$%&'*+\/=?^_`{|}~\p{L}\p{N}-.]+"
        + @"|""""[^""""]+""""))"
        + @"(?<!.{64})@(?<domain>(?:[\w\p{L}\p{N}-]+\.[A-Za-z\p{L}]{2,})"
        + @"|(?:0|1\d{0,2}|2[0-4]\d|25[0-5])"
        + @"(?:.(?:0|1\d{0,2}|2[0-4]\d|25[0,5])){3}"
        + @"(?::\d)?)(?<!.{255}))(?<!.{320})$";

    /// <summary>
    /// Regular expression used to validate user passwords.
    /// </summary>
    /// <remarks>
    /// Requires at least one uppercase letter, one lowercase letter, one digit, one non-word symbol,
    /// and a length between 8 and 25 characters.
    /// </remarks>
    [StringSyntax("Regex")]
    public const string PasswordValidationPattern =
        @"^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^\w\s]).{8,25}$";
}
