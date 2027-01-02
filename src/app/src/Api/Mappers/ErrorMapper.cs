using Microsoft.Extensions.Validation;
using MsgnR.Server.Services.Result;
using AspNetCoreProblemDetails = Microsoft.AspNetCore.Mvc.ProblemDetails;

namespace MsgnR.Server.Api.Mappers;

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



        return errorResponse switch
        {
            ErrorResponse.ValidationError validationError =>
                new ExtendedProblemDetails
                {
                    Status = validationError.StatusCode,
                    Detail = errorResponse.PublicMessage,
                    FieldErrors = validationError.FieldErrors,
                    Tags = validationError.Tags,
                },
            _=> new ExtendedProblemDetails
            {
                Status = errorResponse.StatusCode,
                Detail = errorResponse.PublicMessage,
            },
        };
    }
}
