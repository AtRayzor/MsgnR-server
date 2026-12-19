using MessageR.Server.Core;

namespace MessengeR.Server.Services.Result;

/// <summary>
/// Represents an error response returned from a use case operation.
/// </summary>
/// <param name="Message">The internal error message for logging and debugging.</param>
/// <param name="PublicMessage">The user-facing error message. If null, the internal message may be used.</param>
/// <param name="StatusCode">The HTTP status code associated with this error. Defaults to 400.</param>
/// <param name="FieldErrors">A dictionary of field-specific validation errors, keyed by field name.</param>
/// <param name="Tags">Additional metadata tags associated with the error.</param>
public sealed record ErrorResponse(
    string Message,
    string? PublicMessage = null,
    int StatusCode = 400,
    Dictionary<string, string>? FieldErrors = null,
    Dictionary<string, string>? Tags = null
)
{
    public static ErrorResponse FromValidationResponse(ValidationResponse response) =>
        !response.IsValid
            ? new ErrorResponse(response.Message)
            : throw new ArgumentException(null, nameof(response));
}
