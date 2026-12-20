using Mediator;
using MessengeR.Server.Services.Result;

namespace MessageR.Server.Api.Mappers;

public static class UseCaseResultMappers
{
    extension<T>(UseCaseResult<T> useCaseResult)
    {
        public IResult ToResult() => useCaseResult switch
        {
            FailureResult(var error) => Results.Problem(
                error.ToProblemDetails()
            ),
            SuccessResult<T> successResult =>
                successResult switch
                {
                    (Unit, 204) => Results.NoContent(),
                    (Unit, 202) => Results.Accepted(),
                    var (value, statusCode) => Results.Json(
                        value,
                        statusCode: statusCode
                    )
                },
        };

        public IResult BindToResult(Func<T, IResult> func) =>
            useCaseResult switch
            {
                FailureResult(var error) => Results.Problem(
                    error.ToProblemDetails()
                ),
                SuccessResult<T>(var value, _) => func(value),
            };
    }
}