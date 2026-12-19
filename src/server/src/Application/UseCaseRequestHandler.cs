using Mediator;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services;

public interface IUseCaseRequestHandler<in TRequest>
    : IRequestHandler<TRequest, UseCaseResult<Unit>>
    where TRequest : IUseCaseRequest;

public interface IUseCaseRequestHandler<in TRequest, TResponse>
    : IRequestHandler<TRequest, TResponse>
    where TRequest : IRequest<TResponse>;

public interface IUseCaseQueryHandler<in TRequest, TResponse>
    : IQueryHandler<TRequest, UseCaseResult<TResponse>>
    where TRequest : IQuery<UseCaseResult<TResponse>>;

public interface IUseCaseCommandHandler<in TRequest, TResponse>
    : ICommandHandler<TRequest, UseCaseResult<TResponse>>
    where TRequest : ICommand<UseCaseResult<TResponse>>;

public interface IUseCaseCommandHandler<in TRequest> : IUseCaseCommandHandler<TRequest, Unit>
    where TRequest : ICommand<UseCaseResult<Unit>>;
