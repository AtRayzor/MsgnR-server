namespace MessageR.Server.Api.Middleware;

public partial class LoggingMiddleware(ILogger<LoggingMiddleware> logger) : IMiddleware
{
    public async Task InvokeAsync(HttpContext context, RequestDelegate next)
    {
#if DEBUG || STAGING
        context.Request.EnableBuffering();

        if (context.Request.Path.Value is not ("/health" or "/api/v1/connection-check"))
        {
            LogRequest(logger, context.Request.Method, context.Request.Path);

            var requestReader = new StreamReader(context.Request.Body);

            if (await requestReader.ReadToEndAsync() is { Length: > 0 } requestBody)
            {
                LogJsonContent(logger, context.Request.Method, context.Request.Path, requestBody);
            }

            if (context.Request.Body.CanSeek)
            {
                context.Request.Body.Position = 0;
            }
        }
#else
        LogRequest(logger, context.Request.Method, context.Request.Path);
#endif
        await next(context);

        if (context.Request.Path is { Value: { } path } && path.Contains("message:send"))
        {
            _ = "anchor";
        }

        LogResponse(
            logger,
            context.Request.Method,
            context.Request.Path,
            context.Response.StatusCode
        );

        /*#if DEBUG
                if (!context.Response.Body.CanSeek) { }
        
                var responseReader = new StreamReader(context.Response.Body);
                if (await responseReader.ReadToEndAsync() is { Length: > 0 } responseBody)
                {
                    LogJsonResponseContent(
                        logger,
                        context.Request.Method,
                        context.Request.Path,
                        responseBody
                    );
        
                    context.Response.Body.Position = 0;
                }
        
        #endif*/
    }

    [LoggerMessage(
        LogLevel.Information,
        "A {httpMethod} request has been received at '{endpointRoute}'."
    )]
    private static partial void LogRequest(ILogger logger, string httpMethod, string endpointRoute);

#if DEBUG || STAGING
    [LoggerMessage(
        LogLevel.Information,
        "The {httpMethod} request at route {route} has the following elements."
            + "JSON body:\n {BodyContent}"
    )]
    private static partial void LogJsonContent(
        ILogger logger,
        string httpMethod,
        string route,
        string bodyContent
    );
#endif

    [LoggerMessage(
        LogLevel.Information,
        "A response was returned to a {httpMethod}  request from '{endpointRoute}' with status code {statusCode}."
    )]
    private static partial void LogResponse(
        ILogger logger,
        string httpMethod,
        string endpointRoute,
        int statusCode
    );

#if DEBUG || STAGING
    [LoggerMessage(
        LogLevel.Information,
        "The response to the {httpMethod} request at route {route} returned the following JSON body content."
            + "JSON body:\n {BodyContent}"
    )]
    private static partial void LogJsonResponseContent(
        ILogger logger,
        string httpMethod,
        string route,
        string bodyContent
    );
#endif
}
