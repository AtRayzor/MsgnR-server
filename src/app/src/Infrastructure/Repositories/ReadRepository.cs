using System.Runtime.CompilerServices;
using Microsoft.EntityFrameworkCore;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Abstractions.Specs;
using MsgnR.Server.Infrastructure.Db;
using MsgnR.Server.Infrastructure.Specifications;

namespace MsgnR.Server.Infrastructure.Repositories;

public class ReadRepository<TPersistenceModel>(MessageRDbContext dbContext)
    : IReadRepository<TPersistenceModel>
    where TPersistenceModel : class, IDataPersistenceModel<Guid>
{
    public async ValueTask<TReadModel?> ReadAsync<TReadModel>(
        IQuerySpecification<TPersistenceModel, TReadModel> spec,
        CancellationToken ct = default
    )
        where TReadModel : IReadModel =>
        await dbContext.Set<TPersistenceModel>().ApplySpec(spec).SingleOrDefaultAsync(ct);

    public async ValueTask<IEnumerable<TReadModel>> ReadManyAsync<TReadModel>(
        IQuerySpecification<TPersistenceModel, TReadModel> spec,
        CancellationToken ct = default
    )
        where TReadModel : IReadModel =>
        await dbContext.Set<TPersistenceModel>().ApplySpec(spec).ToListAsync(ct);

    public async ValueTask<IEnumerable<TReadModel>> ReadManyFromAsync<TReadModel>(
        IQuerySpecification<TPersistenceModel, IEnumerable<TReadModel>> spec,
        CancellationToken ct = default
    )
        where TReadModel : IReadModel =>
        await dbContext.Set<TPersistenceModel>().ApplySpec(spec).ToListAsync(cancellationToken: ct);

    public async ValueTask<TValue?> ReadValueAsync<TValue>(
        IQuerySpecification<TPersistenceModel, TValue> spec,
        CancellationToken ct = default
    )
        where TValue : notnull =>
        await dbContext.Set<TPersistenceModel>().ApplySpec(spec).SingleOrDefaultAsync(ct);

    public ConfiguredCancelableAsyncEnumerable<TReadModel> ReadStreamAsync<TReadModel>(
        IQuerySpecification<TPersistenceModel, TReadModel> spec,
        CancellationToken ct = default
    )
        where TReadModel : IReadModel =>
        dbContext.Set<TPersistenceModel>().ApplySpec(spec).ToAsyncEnumerable().WithCancellation(ct);
}
