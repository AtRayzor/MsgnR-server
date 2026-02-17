using System.Runtime.CompilerServices;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;

namespace MessageR.Server.Domain;

public interface IReadRepository<TPersistenceModel>
    where TPersistenceModel : IDataPersistenceModel<Guid>
{
    ValueTask<TReadModel?> ReadAsync<TReadModel>(
        IQuerySpecification<TPersistenceModel, TReadModel> spec,
        CancellationToken ct = default
    )
        where TReadModel : IReadModel;

    ValueTask<IEnumerable<TReadModel>> ReadManyAsync<TReadModel>(
        IQuerySpecification<TPersistenceModel, TReadModel> spec,
        CancellationToken ct = default
    )
        where TReadModel : IReadModel;

    ValueTask<IEnumerable<TReadModel>> ReadManyFromAsync<TReadModel>(
        IQuerySpecification<TPersistenceModel, IEnumerable<TReadModel>> spec,
        CancellationToken ct = default
    )
        where TReadModel : IReadModel;

    ValueTask<TValue?> ReadValueAsync<TValue>(
        IQuerySpecification<TPersistenceModel, TValue> spec,
        CancellationToken ct = default
    )
        where TValue : notnull;

    ConfiguredCancelableAsyncEnumerable<TReadModel> ReadStreamAsync<TReadModel>(
        IQuerySpecification<TPersistenceModel, TReadModel> spec,
        CancellationToken ct = default
    )
        where TReadModel : IReadModel;
}
