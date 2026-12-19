namespace AppHost.Integrations.Utils;

internal static class RouteUtils
{
    /// <summary>
    /// Normalizes a route name into lowercase kebab-case.
    /// Rules:
    /// - Keep Unicode letters and digits; convert letters to lowercase.
    /// - Insert a dash between lowercase/digit -> uppercase transitions.
    /// - Split acronyms like "URLParser" into "url-parser" (dash before the last capital when followed by lowercase).
    /// - Treat any non letter/digit (including spaces and underscores) as a separator; collapse multiple separators into a single dash.
    /// - Preserve a single dash between words; trim leading/trailing dashes.
    /// - If input is empty or normalization results in nothing, return empty string.
    /// </summary>
    public static string NormalizeRouteName(ReadOnlySpan<char> input)
    {
        if (input.IsEmpty)
        {
            return string.Empty;
        }

        const char dash = '-';
        Span<char> destination = stackalloc char[2 * input.Length];
        var destIndex = 0;
        CharType? previousType = null;

        for (var i = 0; i < input.Length; i++)
        {
            var ch = input[i];
            var charType = GetCharType(ch);

            if (charType is CharType.Special)
            {
                previousType = charType;

                continue;
            }

            ch = char.ToLowerInvariant(ch);

            if (previousType is null || charType == previousType)
            {
                destination[destIndex++] = ch;
                previousType = charType;

                continue;
            }

            switch (previousType, charType)
            {
                case (CharType.LetterUpperOrUnicode, CharType.LetterLower)
                    when i > 1 && GetCharType(input[i - 2]) is not CharType.LetterUpperOrUnicode:
                case (CharType.LetterUpperOrUnicode or CharType.LetterLower, CharType.Digit)
                    when i > 0 && input[i - 1] is 'v':
                {
                    destination[destIndex++] = ch;

                    break;
                }
                case (CharType.LetterLower or CharType.Digit, CharType.LetterUpperOrUnicode):
                case (
                    CharType.Special,
                    CharType.LetterLower
                        or CharType.LetterUpperOrUnicode
                        or CharType.Digit
                ):
                case (CharType.LetterLower or CharType.LetterUpperOrUnicode, CharType.Digit):
                case (CharType.LetterUpperOrUnicode, CharType.LetterLower) when ch is 'v':
                {
                    destination[destIndex++] = dash;
                    destination[destIndex++] = ch;

                    break;
                }
                case (CharType.LetterUpperOrUnicode, CharType.LetterLower):
                {
                    (destination[destIndex - 1], destination[destIndex]) = (
                        dash,
                        destination[destIndex - 1]
                    );
                    destIndex++;
                    destination[destIndex++] = ch;

                    break;
                }
            }

            previousType = charType;
        }

        var startIndex = destination[0] is not dash ? 0 : 1;

        return new string(destination[startIndex..destIndex]);

        static CharType GetCharType(char ch)
        {
            if (char.IsLower(ch))
            {
                return CharType.LetterLower;
            }

            if (char.IsLetter(ch))
            {
                return CharType.LetterUpperOrUnicode;
            }

            if (char.IsDigit(ch))
            {
                return CharType.Digit;
            }

            return CharType.Special;
        }
    }

    extension(string name)
    {
        public string ToKebabCase() => NormalizeRouteName(name);
    }

    private enum CharType : byte
    {
        Digit,
        LetterLower,
        LetterUpperOrUnicode,
        Special,
    }
}
