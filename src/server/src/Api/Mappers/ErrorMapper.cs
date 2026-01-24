using MessengeR.Server.Services.Result;
using AspNetCoreProblemDetails = Microsoft.AspNetCore.Mvc.ProblemDetails;

namespace MessageR.Server.Api.Mappers;

public sealed class ExtendedProblemDetails : AspNetCoreProblemDetails
{
    public Dictionary<string, string>? FieldErrors { get; set; }
    public Dictionary<string, string>? Tags { get; set; }
}

public static class ErrorMapper
{
    extension(ErrorResponse errorResponse)
    {
        public ExtendedProblemDetails ToProblemDetails() => MapToProblemDetails(errorResponse);
    }

    public static ExtendedProblemDetails MapToProblemDetails(ErrorResponse errorResponse)
    {
        return new ExtendedProblemDetails
        {
            Status = errorResponse.StatusCode,
            Detail = errorResponse.PublicMessage,
            FieldErrors = errorResponse.FieldErrors,
            Tags = errorResponse.Tags,
        };
    }
}
