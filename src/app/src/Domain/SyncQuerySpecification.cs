using System.Linq.Expressions;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Abstractions.Specs;

namespace MsgnR.Server.Domain;

public abstract class SyncQuerySpecification<TPersistenceModel, TProjection, TThis>
    : ISyncQuerySpecification<TPersistenceModel, TProjection>
    where TPersistenceModel : class, ISyncablePersistenceModel<Guid>
    where TProjection : ISyncReadModel
    where TThis : SyncQuerySpecification<TPersistenceModel, TProjection, TThis>, new()
{
    public Expression<Func<TPersistenceModel, bool>> Predicate { get; protected set; } = null!;

    public abstract Expression<Func<TPersistenceModel, TProjection>> Projection { get; }

    public static TThis Create(DateTimeOffset afterTime) =>
        new()
        {
            Predicate = e =>
                e.ResourceCreatedAt > afterTime
                || e.ResourceUpdatedAt > afterTime
                || e.ResourceDeletedAt > afterTime,
        };
}
