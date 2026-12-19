namespace MessageR.Server.Core.Values;

public sealed record PhoneNumber(string Normalized)
{
    public static PhoneNumber Create(string normalized) => new(normalized);

    public static PhoneNumber? CreateOrNull(string? normalized) =>
        normalized is not null ? new PhoneNumber(normalized) : null;
}
