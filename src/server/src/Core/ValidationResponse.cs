using System.Diagnostics.CodeAnalysis;

namespace MessageR.Server.Core;

public readonly record struct ValidationResponse(
    [property: MemberNotNullWhen(false, nameof(ValidationResponse.Message))] bool IsValid,
    string? Message
)
{
    public static ValidationResponse Valid => new(true, null);

    public static ValidationResponse Invalid(string message) => new(false, message);
}
