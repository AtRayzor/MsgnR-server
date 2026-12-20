using System.Runtime.CompilerServices;

namespace MessageR.Server.Core.Utils;

/// <summary>
/// Utilities and extension members for working with strings.
/// </summary>
public static class StringUtils
{
    /// <summary>
    /// Extension members for <see cref="string"/> values.
    /// </summary>
    /// <param name="str">The target string instance.</param>
    extension(string str)
    {
        /// <summary>
        /// Gets a value indicating whether the string is empty or consists only of white-space characters.
        /// </summary>
        public bool IsEmptyOrWhiteSpace => str.IsEmpty || str.IsWhiteSpace();

        /// <summary>
        /// Gets a value indicating whether the string is null or empty.
        /// </summary>
        [OverloadResolutionPriority(int.MaxValue)]
        public bool IsEmpty => string.IsNullOrEmpty(str);

        /// <summary>
        /// Converts the string to camelCase.
        /// </summary>
        public string ToCamelCase() => FormatAsCamelCase(str);
    }

    /// <summary>
    /// Extension members for <see cref="Span{T}"/> values.
    /// </summary>
    /// <param name="span">The target span.</param>
    extension(Span<char> span)
    {
        /// <summary>
        /// Gets a value indicating whether the span consists only of white-space characters.
        /// </summary>
        public bool IsWhiteSpace => span.IsWhiteSpace();
    }

    private static string FormatAsCamelCase(ReadOnlySpan<char> input)
    {
        var trimmed = input.Trim();
        if (trimmed.IsEmpty)
        {
            return string.Empty;
        }

        Span<char> word = stackalloc char[trimmed.Length];
        var wordIdx = 0;
        Span<char> buffer = stackalloc char[trimmed.Length];
        var builder = new StringBuilderLight(buffer);
        var hasAtLeastOneLetterChar = false;

        for (var i = 0; i < input.Length; i++)
        {
            var currentChar = input[i];

            if (!char.IsLetterOrDigit(currentChar))
            {
                if (currentChar is '-' or '_' or ' ')
                {
                    continue;
                }

                throw new ArgumentException(
                    $"The character '{currentChar}' is not permitted. "
                        + $"Only letters, digits, spaces, dashes,"
                        + $" and underscores are permitted.",
                    nameof(input)
                );
            }

            if (i is 0)
            {
                if (char.IsDigit(currentChar))
                {
                    throw new ArgumentException(
                        "The first alphanumeric character should not be a digit.",
                        nameof(input)
                    );
                }

                word[wordIdx++] = char.ToLowerInvariant(currentChar);
                hasAtLeastOneLetterChar = !hasAtLeastOneLetterChar
                    ? char.IsLetter(currentChar)
                    : hasAtLeastOneLetterChar;

                continue;
            }

            var previousChar = input[i - 1];

            if (
                hasAtLeastOneLetterChar
                && char.IsLetter(currentChar)
                && previousChar is '-' or '_' or ' '
            )
            {
                // Flush the accumulated word into the builder.
                builder.Append(word[..wordIdx]);
                word.Clear();
                wordIdx = 0;
                // Capitalize the first letter of the next word if we already appended a prior word.
                var capitalize = builder.BytesWritten > 0;
                word[wordIdx++] = capitalize
                    ? char.ToUpperInvariant(currentChar)
                    : char.ToLowerInvariant(currentChar);
                hasAtLeastOneLetterChar = true;

                continue;
            }

            hasAtLeastOneLetterChar = !hasAtLeastOneLetterChar
                ? char.IsLetter(currentChar)
                : hasAtLeastOneLetterChar;

            if (char.IsLower(currentChar) && char.IsUpper(previousChar))
            {
                if (wordIdx > 0)
                {
                    builder.Append(word[..(wordIdx - 1)]);
                }

                word.Clear();
                wordIdx = 0;
                word[wordIdx++] = previousChar;
                word[wordIdx++] = currentChar;

                continue;
            }

            word[wordIdx++] = char.ToLowerInvariant(currentChar);
        }

        if (!hasAtLeastOneLetterChar)
        {
            throw new ArgumentException("Invalid input.", nameof(input));
        }

        // Ensure first character is lowercase in final output (camelCase requirement)
        if (builder.BytesWritten > 0)
        {
            builder.ReplaceAt(0, char.ToLowerInvariant(builder[0]));
        }

        builder.Append(word[..wordIdx]);

        return builder.ToString();
    }
}
