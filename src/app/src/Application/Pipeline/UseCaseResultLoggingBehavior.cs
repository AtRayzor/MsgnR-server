using System.Text.Json;
using Mediator;
using Microsoft.Extensions.Logging;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Pipeline;

public interface IUseCaseResultLoggingBehavior<TRequest, TResponse>
    : IPipelineBehavior<TRequest, TResponse>
    where TRequest : IMessage;

public partial class UseCaseResultLoggingBehavior<TRequest, TResponse>(
    ILogger<UseCaseResultLoggingBehavior<TRequest, TResponse>> logger
) : IUseCaseResultLoggingBehavior<TRequest, TResponse>
    where TRequest : IMessage
{
    public async ValueTask<TResponse> Handle(
        TRequest message,
        MessageHandlerDelegate<TRequest, TResponse> next,
        CancellationToken ct
    )
    {
        var modelName = message.GetType().FullName ?? "[Unknown]";
        var returned = await next(message, ct);

        if (returned is not IUseCaseResult { Value: var result })
        {
            throw new InvalidOperationException(
                "The returned result is required to be of type 'UseCaseResult'."
            );
        }

        var json = JsonSerializer.Serialize(message);

        if (result is FailureResult failureResult)
        {
            switch (failureResult.Error)
            {
                case ErrorResponse.RuntimeError(var exception):
                {
                    LogRuntimeError(logger, modelName, json, exception);
                }
                    break;
                default:
                {
                    LogError(
                        logger,
                        modelName,
                        json,
                        failureResult.Error.Message,
                        failureResult.Error.StatusCode
                    );
                }
                    break;
            }

            return returned;
        }

        LogSuccess(logger, modelName);

        return returned;
    }

    [LoggerMessage(
        LogLevel.Information,
        message: "Handling request with model of type {model}"
    )]
    private static partial void LogRequest(ILogger logger, string model);

    [LoggerMessage(
        LogLevel.Error,
        message:
        "An error occured while trying to handle a request for the model '{model}' with payload {json}."
        + "\nError: {error}\nStatusCode: {statusCode}"
    )]
    private static partial void LogError(
        ILogger logger,
        string model,
        string json,
        string error,
        int statusCode
    );

    [LoggerMessage(
        LogLevel.Error,
        message:
        "A runtime exception was thrown while trying to handle a request for the model '{model}' with payload {json}."
    )]
    private static partial void LogRuntimeError(
        ILogger logger,
        string model,
        string json,
        Exception exception
    );

    [LoggerMessage(
        LogLevel.Information,
        message: "A request was successfully handled for the model '{model}'"
    )]
    private static partial void LogSuccess(ILogger logger, string model);
}