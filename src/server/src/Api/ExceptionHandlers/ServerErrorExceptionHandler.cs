using Microsoft.AspNetCore.Diagnostics;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.ExceptionHandlers;

public partial class ServerErrorExceptionHandler(ILogger<ServerErrorExceptionHandler> logger)
    : IExceptionHandler
{
    public async ValueTask<bool> TryHandleAsync(
        HttpContext httpContext,
        Exception exception,
        CancellationToken cancellationToken
    )
    {
        LogException(logger, exception.Message, exception.StackTrace);

        var problemDetail = new ProblemDetails { Detail = exception.Message, Status = 500 };
        await httpContext.Response.WriteAsJsonAsync(problemDetail, cancellationToken);

        return true;
    }

    [LoggerMessage(
        LogLevel.Error,
        "An internal server error has occurred as a result of the following exception.\n{message}\nStack trace: {stackTrace}"
    )]
    private static partial void LogException(ILogger logger, string message, string? stackTrace);
}
