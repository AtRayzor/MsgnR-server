using MessageR.Server.Core;

namespace MessageR.Server.Domain;

public interface IRepository<TRoot, in TId>
    where TRoot : AggregateRoot<TId>
    where TId : ITypeSafeId<Guid>
{
    ValueTask<TRoot?> GetAsync(TId id);
    ValueTask StoreAsync(TRoot aggregateRoot);
    ValueTask DeleteAsync(TId id);
}
