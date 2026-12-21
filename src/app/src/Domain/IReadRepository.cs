using System.Runtime.CompilerServices;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Abstractions.Specs;

namespace MsgnR.Server.Domain;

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
