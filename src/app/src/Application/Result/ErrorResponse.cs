using Microsoft.AspNetCore.Mvc;
using MsgnR.Server.Core;

namespace MsgnR.Server.Services.Result;

/// <summary>
/// Represents an error response returned from a use case operation.
/// </summary>
/// <param name="Message">The internal error message for logging and debugging.</param>
/// <param name="PublicMessage">The user-facing error message. If null, the internal message may be used.</param>
/// <param name="StatusCode">The HTTP status code associated with this error. Defaults to 400.</param>
public closed record ErrorResponse(
    string Message,
    string? PublicMessage = null,
    int StatusCode = 400
)
{
    public sealed record Standard(
    string Message,
    string? PublicMessage = null,
    int StatusCode = 400
        ): ErrorResponse(Message, PublicMessage, StatusCode);

    public sealed record ValidationError(
        string Message,
        Dictionary<string, string>? FieldErrors = null,
        Dictionary<string, string>? Tags = null
    ) : ErrorResponse(Message);

    public sealed record RuntimeError(
        Exception Exception
        ): ErrorResponse(Exception.Message, StatusCode: 500);
    
    
    public static ErrorResponse FromValidationResponse(ValidationResponse response) =>
        !response.IsValid
            ? new ValidationError(response.Message)
            : throw new ArgumentException(null, nameof(response));
}
