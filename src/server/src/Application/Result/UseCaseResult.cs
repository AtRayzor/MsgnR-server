using System.Diagnostics.CodeAnalysis;

namespace MessengeR.Server.Services.Result;

/// <summary>
/// Factory methods for creating use case results.
/// </summary>
public static class UseCaseResult
{
    /// <summary>
    /// Creates a successful use case result with a DTO payload.
    /// </summary>
    /// <typeparam name="T">The type of the DTO.</typeparam>
    /// <param name="dto">The DTO to return.</param>
    /// <param name="statusCode">The HTTP status code. Defaults to 200.</param>
    /// <returns>A successful use case result.</returns>
    public static UseCaseResult<T> Success<T>(T dto, int statusCode = 200) => new(dto, statusCode);

    /// <summary>
    /// Creates a failed use case result with an error response.
    /// </summary>
    /// <typeparam name="T">The type of the DTO.</typeparam>
    /// <param name="error">The error response.</param>
    /// <param name="statusCode">The HTTP status code. Defaults to 400.</param>
    /// <returns>A failed use case result.</returns>
    public static UseCaseResult<T> Failure<T>(ErrorResponse error, int statusCode = 400) =>
        new(error, statusCode);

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
}

/// <summary>
/// Represents the result of a use case operation, containing either a success DTO or an error response.
/// </summary>
/// <typeparam name="T">The type of the DTO returned on success.</typeparam>
public class UseCaseResult<T>
{
    /// <summary>
    /// Gets the HTTP status code for this result.
    /// </summary>
    public int StatusCode { get; }

    [MemberNotNullWhen(false, nameof(Error))]
    [MemberNotNullWhen(true, nameof(Dto))]
    public bool Success { get; }
    public T? Dto { get; }

    /// <summary>
    /// The error response, if the operation failed.
    /// </summary>
    public ErrorResponse? Error { get; }

    private UseCaseResult(int statusCode)
    {
        StatusCode = statusCode;
        Success = statusCode < 400;
    }

    internal UseCaseResult(T dto, int statusCode)
        : this(statusCode)
    {
        if (statusCode >= 400)
        {
            throw new ArgumentException(
                "A DTO response may only be returned " + "when the status code is less the 400."
            );
        }

        Dto = dto;
    }

    internal UseCaseResult(ErrorResponse error, int statusCode)
        : this(statusCode)
    {
        if (statusCode < 400)
        {
            throw new ArgumentException(
                "An error response may only be returned "
                    + "when the status code is 400 or greater."
            );
        }

        Error = error.StatusCode == StatusCode ? error : error with { StatusCode = StatusCode };
    }

    /// <summary>
    /// Tries to retrieve the DTO from a successful result.
    /// </summary>
    /// <param name="dto">The DTO if the result was successful; otherwise, default.</param>
    /// <returns><c>true</c> if the result contains a DTO; otherwise, <c>false</c>.</returns>
    public bool TryGetDto([MaybeNullWhen(returnValue: false)] out T dto)
    {
        dto = Dto;

        return Dto is not null;
    }

    /// <summary>
    /// Tries to retrieve the error response from a failed result.
    /// </summary>
    /// <param name="error">The error response if the result failed; otherwise, default.</param>
    /// <returns><c>true</c> if the result contains an error; otherwise, <c>false</c>.</returns>
    public bool TryGetError([MaybeNullWhen(returnValue: false)] out ErrorResponse error)
    {
        error = Error;

        return Error is not null;
    }

    /// <summary>
    /// Executes an action based on whether the result is successful or failed.
    /// </summary>
    /// <param name="whenSuccess">Action to execute if the result is successful.</param>
    /// <param name="whenError">Action to execute if the result is failed.</param>
    public void Do(Action<T> whenSuccess, Action<ErrorResponse> whenError) { }

    /// <summary>
    /// Executes an asynchronous function based on whether the result is successful or failed.
    /// </summary>
    /// <param name="whenSuccess">Function to execute if the result is successful.</param>
    /// <param name="whenError">Function to execute if the result is failed.</param>
    /// <returns>A task representing the asynchronous operation.</returns>
    public Task DoAsync(Func<T, Task> whenSuccess, Func<ErrorResponse, Task> whenError)
    {
        if (Success && Dto is not null)
        {
            return whenSuccess(Dto);
        }

        return Error is not null
            ? whenError(Error)
            : Task.FromException(new InvalidOperationException());
    }

    public UseCaseResult<U> Select<U>(Func<T, U> selector)
    {
        return Success ? UseCaseResult.Success(selector(Dto)) : UseCaseResult.Failure<U>(Error);
    }

    public UseCaseResult<U> CastIfError<U>()
    {
        return !Success
            ? UseCaseResult.Failure<U>(Error)
            : throw new InvalidOperationException("When Success is true use Select instead.");
    }
}
