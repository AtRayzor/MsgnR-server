using Microsoft.AspNetCore.Diagnostics;
using ProblemDetails = Microsoft.AspNetCore.Mvc.ProblemDetails;

namespace MessageR.Server.Api.ExceptionHandlers;

public class BadHttpRequestExceptionHandler(ILogger<BadHttpRequestExceptionHandler> logger)
    : IExceptionHandler
{
    public async ValueTask<bool> TryHandleAsync(
        HttpContext httpContext,
        Exception exception,
        CancellationToken ct
    )
    {
        if (
            exception
            is not BadHttpRequestException { Message: var message, StatusCode: var statusCode }
        )
        {
            return false;
        }

        logger.LogError(
            "An error occured with HTTP status {status}.\n{message}",
            statusCode,
            message
        );

        var problemDetails = new ProblemDetails { Status = statusCode, Detail = message };

        httpContext.Response.StatusCode = statusCode;
        await httpContext.Response.WriteAsJsonAsync(problemDetails, ct);

        return true;
    }
}
