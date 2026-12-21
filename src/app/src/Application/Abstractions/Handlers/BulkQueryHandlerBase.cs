using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Abstractions.Specs;
using MsgnR.Server.Services.Abstractions.Dtos;
using MsgnR.Server.Services.Mappers;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Abstractions.Handlers;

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

            return Enumerable.ToList<TResponse>(
                (await readRepository.ReadManyAsync(spec, cancellationToken)).ToDtos<
                    TId,
                    TRead,
                    TResponse
                >()
            );
        }
        catch (Exception exc)
        {
            return exc;
        }
    }
}
