using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Errors;

internal static class ErrorResults
{
    private const string ShouldNeverBeExecutedMessage =
        "A section of code was reached which should never have been executed.  "
        + "If you are seeing this error message, most likely a variable with a "
        + "union or closed type has been set to an invalid value. "
        + "This may happen when since the C# compiler does not ensure true exhaustive "
        + "type checkings in all cases.";

    public static ErrorResponse ShouldNeverBeExecuted() => new ErrorResponse.Standard(ShouldNeverBeExecutedMessage);
}
