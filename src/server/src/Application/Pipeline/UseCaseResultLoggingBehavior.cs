using Mediator;
using MessengeR.Server.Services.Result;
using Microsoft.Extensions.Logging;

namespace MessengeR.Server.Services.Pipeline;

public interface IUseCaseResultLoggingBehavior<TRequest, TResponse, TDto>
    : IPipelineBehavior<TRequest, TResponse>
    where TRequest : IMessage
    where TResponse : UseCaseResult<TDto>;

public partial class UseCaseResultLoggingBehavior<TRequest, TResponse, TDto>(
    ILogger<UseCaseResultLoggingBehavior<TRequest, TResponse, TDto>> logger
) : IUseCaseResultLoggingBehavior<TRequest, TResponse, TDto>
    where TRequest : IMessage
    where TResponse : UseCaseResult<TDto>
{
    public async ValueTask<TResponse> Handle(
        TRequest message,
        MessageHandlerDelegate<TRequest, TResponse> next,
        CancellationToken ct
    )
    {
        var result = await next(message, ct);

        if (message.GetType().FullName is not { } modelName)
        {
            return result;
        }

        if (!result.Success)
        {
            LogError(logger, modelName, result.Error.Message, result.Error.StatusCode);
            return result;
        }

        LogSuccess(logger, modelName);

        return result;
    }

    [LoggerMessage(LogLevel.Information, message: "Handling request with model of type {model}")]
    private static partial void LogRequest(ILogger logger, string model);

    [LoggerMessage(
        LogLevel.Error,
        message: "An error occured while trying to a request for the model '{model}'."
            + "\nError: {error}\nStatusCode: {statusCode}"
    )]
    private static partial void LogError(
        ILogger logger,
        string model,
        string error,
        int statusCode
    );

    [LoggerMessage(
        LogLevel.Information,
        message: "A request was successfully handled for the model '{model}'"
    )]
    private static partial void LogSuccess(ILogger logger, string model);
}
