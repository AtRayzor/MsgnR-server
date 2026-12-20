using System.Runtime.CompilerServices;
using Mediator;

namespace MessengeR.Server.Services.Result;

/// <summary>
/// Factory methods for creating use case results.
/// </summary>
public static class UseCaseResult
{
    extension<T, R>(UseCaseResult<T> useCaseResult)
    {
        public UseCaseResult<R> Map(Func<T, R> func) =>
            useCaseResult switch
            {
                FailureResult failureResult => failureResult,
                SuccessResult<T>(var value, var statusCode) => Success(
                    func(value),
                    statusCode: statusCode
                ),
            };
    }

    /// <summary>
    /// Creates a successful use case result with a DTO payload.
    /// </summary>
    /// <typeparam name="T">The type of the DTO.</typeparam>
    /// <param name="dto">The DTO to return.</param>
    /// <param name="statusCode">The HTTP status code. Defaults to 200.</param>
    /// <returns>A successful use case result.</returns>
    public static UseCaseResult<T> Success<T>(T dto, int statusCode = 200) =>
        new SuccessResult<T>(dto, statusCode);

    public static UseCaseResult<Unit> Success(int statusCode = 204) =>
        new SuccessResult<Unit>(Unit.Value, statusCode);

    /// <summary>
    /// Creates a failed use case result with an error response.
    /// </summary>
    /// <typeparam name="T">The type of the DTO.</typeparam>
    /// <param name="error">The error response.</param>
    /// <param name="statusCode">The HTTP status code. Defaults to 400.</param>
    /// <returns>A failed use case result.</returns>
    public static UseCaseResult<T> Failure<T>(ErrorResponse error, int statusCode = 400) =>
        new FailureResult(error with { StatusCode = statusCode });

    public static UseCaseResult<Unit> Failure(ErrorResponse error, int statusCode = 400) =>
        Failure<Unit>(error, statusCode);

    public static UseCaseResult<Unit> Failure(string message, int statusCode = 400) =>
        Failure<Unit>(message, statusCode);

    /// <summary>
    /// Creates a failed use case result with an error message.
    /// </summary>
    /// <typeparam name="T">The type of the DTO.</typeparam>
    /// <param name="message">The error message.</param>
    /// <returns>A failed use case result.</returns>
    public static UseCaseResult<T> Failure<T>(string message) =>
        Failure<T>(new ErrorResponse(message));

    /// <summary>
    /// Creates a failed use case result with an error message and status code.
    /// </summary>
    /// <typeparam name="T">The type of the DTO.</typeparam>
    /// <param name="message">The error message.</param>
    /// <param name="statusCode">The HTTP status code.</param>
    /// <returns>A failed use case result.</returns>
    public static UseCaseResult<T> Failure<T>(string message, int statusCode) =>
        Failure<T>(new ErrorResponse(message, StatusCode: statusCode), statusCode);

    /// <summary>
    /// Creates a failed use case result with internal and public error messages.
    /// </summary>
    /// <typeparam name="T">The type of the DTO.</typeparam>
    /// <param name="message">The internal error message.</param>
    /// <param name="publicMessage">The user-facing error message.</param>
    /// <returns>A failed use case result.</returns>
    public static UseCaseResult<T> Failure<T>(string message, string publicMessage) =>
        Failure<T>(new ErrorResponse(message, publicMessage));

    /// <summary>
    /// Creates a failed use case result with internal and public error messages, and a status code.
    /// </summary>
    /// <typeparam name="T">The type of the DTO.</typeparam>
    /// <param name="message">The internal error message.</param>
    /// <param name="publicMessage">The user-facing error message.</param>
    /// <param name="statusCode">The HTTP status code.</param>
    /// <returns>A failed use case result.</returns>
    public static UseCaseResult<T> Failure<T>(
        string message,
        string publicMessage,
        int statusCode
    ) => Failure<T>(new ErrorResponse(message, publicMessage, StatusCode: statusCode), statusCode);

    /// <summary>
    /// Creates a failed use case result with internal and public error messages, and metadata tags.
    /// </summary>
    /// <typeparam name="T">The type of the DTO.</typeparam>
    /// <param name="message">The internal error message.</param>
    /// <param name="publicMessage">The user-facing error message.</param>
    /// <param name="tags">Additional metadata tags.</param>
    /// <returns>A failed use case result.</returns>
    public static UseCaseResult<T> Failure<T>(
        string message,
        string publicMessage,
        Dictionary<string, string> tags
    ) => Failure<T>(new ErrorResponse(message, publicMessage, Tags: tags));

    /// <summary>
    /// Creates a failed use case result with internal and public error messages, status code, and metadata tags.
    /// </summary>
    /// <typeparam name="T">The type of the DTO.</typeparam>
    /// <param name="message">The internal error message.</param>
    /// <param name="publicMessage">The user-facing error message.</param>
    /// <param name="statusCode">The HTTP status code.</param>
    /// <param name="tags">Additional metadata tags.</param>
    /// <returns>A failed use case result.</returns>
    public static UseCaseResult<T> Failure<T>(
        string message,
        string publicMessage,
        int statusCode,
        Dictionary<string, string> tags
    ) =>
        Failure<T>(
            new ErrorResponse(message, publicMessage, StatusCode: statusCode, Tags: tags),
            statusCode
        );

    public static UseCaseResult<T> Failure<T>(Exception exception) =>
        Failure<T>(new ErrorResponse(Message: exception.Message, StatusCode: 500));
}

/// <summary>
/// Represents the result of a use case operation, containing either a success DTO or an error response.
/// </summary>
/// <typeparam name="T">The type of the DTO returned on success.</typeparam>
[Union]
public readonly struct UseCaseResult<T> : IUnion, IUseCaseResult<T>
{
    private readonly Case _case = Case.Failure;
    private readonly SuccessResult<T> _successResult;

    private readonly FailureResult _failureResult = new(
        new ErrorResponse("The use case result was never assigned a value.")
    );

    public object Value =>
        _case switch
        {
            Case.Success => _successResult,
            _ => _failureResult,
        };

    public bool HasValue => true;

    public UseCaseResult(SuccessResult<T> value)
    {
        _case = Case.Success;
        _successResult = value;
    }

    public UseCaseResult(FailureResult value)
    {
        _case = Case.Failure;
        _failureResult = value;
    }

    public bool TryGetValue(out SuccessResult<T> value)
    {
        value = _successResult;

        return _case == Case.Success;
    }

    public bool TryGetValue(out FailureResult value)
    {
        value = _failureResult;

        return _case == Case.Failure;
    }

    public static explicit operator FailureResult(UseCaseResult<T> result) =>
        result switch
        {
            FailureResult failureResult => failureResult,
            SuccessResult<T> successResult => throw new InvalidCastException(
                "A success result cannot be cast to failure."
            ),
        };

    public static explicit operator SuccessResult<T>(UseCaseResult<T> result) =>
        result switch
        {
            FailureResult failureResult => throw new InvalidCastException(
                "A failure result cannot be cast to success."
            ),
            SuccessResult<T> successResult => successResult,
        };

    public static implicit operator UseCaseResult<T>(T value) => (SuccessResult<T>)value;

    public static implicit operator UseCaseResult<T>(Exception exception) =>
        (FailureResult)exception;

    public static implicit operator UseCaseResult<T>(ErrorResponse errorResponse) =>
        (FailureResult)errorResponse;

    private enum Case
    {
        Success,
        Failure,
    }
}

public readonly record struct SuccessResult<T>(T Value, int StatusCode = 200)
{
    public static implicit operator SuccessResult<T>(T value) => new(value);
}

public readonly record struct FailureResult(ErrorResponse Error)
{
    public static implicit operator FailureResult(ErrorResponse errorResponse) =>
        new(errorResponse);

    public static implicit operator FailureResult(Exception exception) =>
        new(
            new ErrorResponse(
                Message: $"{exception.Message}\n{string.Join('\n', exception.StackTrace)}",
                StatusCode: 500
            )
        );
}
