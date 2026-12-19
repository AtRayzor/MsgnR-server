namespace MessengeR.Server.Services.Result;

public interface IUseCaseResult
{
    object Value { get; }
}

public interface IUseCaseResult<out T> : IUseCaseResult;
