using Mediator;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services;

public interface IUseCaseRequest<T> : IRequest<UseCaseResult<T>>;

public interface IUseCaseRequest : IUseCaseRequest<Unit>;

public interface IUseCaseQuery<T> : IQuery<UseCaseResult<T>>;

public interface IUseCaseQuery : IUseCaseQuery<Unit>;

public interface IUseCaseCommand<T> : ICommand<UseCaseResult<T>>;

public interface IUseCaseCommand : IUseCaseCommand<Unit>;
