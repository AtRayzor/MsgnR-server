using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain;
using MessengeR.Server.Services.Abstractions.Dtos;
using MessengeR.Server.Services.Mappers;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Abstractions.Handlers;

public abstract class BulkQueryHandlerBase<TPersistenceModel, TSpec, TId, TRead, TDto, TResponse>(
    IReadRepository<TPersistenceModel> readRepository
) : IUseCaseQueryHandler<TDto, IEnumerable<TResponse>>
    where TPersistenceModel : IDataPersistenceModel<Guid>
    where TSpec : IBulkQuerySpecification<TId, TPersistenceModel, TRead, TSpec>
    where TDto : BulkQueryDtoBase<TId, TResponse>
    where TId : struct, ITypeSafeId<Guid>
    where TRead : BulkQueryReadModel, IBulkQueryReadModel<TId>
    where TResponse : notnull
{
    public async ValueTask<UseCaseResult<IEnumerable<TResponse>>> Handle(
        TDto query,
        CancellationToken cancellationToken
    )
    {
        try
        {
            var spec = query.Content switch
            {
                BulkQueryDtoContent<TId>.ByResourceIds(var resourceIds) => TSpec.Create(
                    resourceIds
                ),
                BulkQueryDtoContent<TId>.ByDelta(var afterTime) => TSpec.Create(
                    query.AccountId,
                    afterTime
                ),
            };

            return (await readRepository.ReadManyAsync(spec, cancellationToken))
                .ToDtos<TId, TRead, TResponse>()
                .ToList();
        }
        catch (Exception exc)
        {
            return exc;
        }
    }
}
