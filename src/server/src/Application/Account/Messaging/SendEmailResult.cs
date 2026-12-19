using System.Runtime.CompilerServices;

namespace MessengeR.Server.Services.Account.Messaging;

[Union]
public readonly struct SendEmailResult : IUnion
{
    private string? ErrorMessage { get; init; } = "No attempt was made to send the email message.";

    public object Value =>
        ErrorMessage is not { } errorMessage
            ? new SuccessResult()
            : new FailureResult(errorMessage);

    public bool HasValue => true;

    public SendEmailResult(SuccessResult value)
    {
        ErrorMessage = null;
    }

    public SendEmailResult(FailureResult value)
    {
        ErrorMessage = value.ErrorMessage;
    }

    public bool TryGetValue(out SuccessResult value)
    {
        value = new SuccessResult();

        return ErrorMessage is null;
    }

    public bool TryGetValue(out FailureResult value)
    {
        value = default;

        if (ErrorMessage is null)
        {
            return false;
        }

        value = new FailureResult(ErrorMessage);

        return true;
    }

    public readonly record struct SuccessResult;

    public readonly record struct FailureResult(string ErrorMessage);

    public static SendEmailResult Success() => new SuccessResult();

    public static SendEmailResult Failure(string errorMessage) => new FailureResult(errorMessage);

    public static explicit operator SuccessResult(SendEmailResult result) =>
        result.TryGetValue(out SuccessResult successResult)
            ? successResult
            : throw new InvalidCastException(
                $"The result is not of type '{nameof(SendEmailResult)}'."
            );

    public static explicit operator FailureResult(SendEmailResult result) =>
        result.TryGetValue(out FailureResult failureResult)
            ? failureResult
            : throw new InvalidCastException(
                $"The result is not of type '{nameof(FailureResult)}'."
            );
}
