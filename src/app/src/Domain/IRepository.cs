using MsgnR.Server.Core.Ids;
using MsgnR.Server.Domain.Abstractions;

namespace MsgnR.Server.Domain;

public interface IRepository<TRoot, in TId>
    where TRoot : AggregateRoot<TId>
    where TId : ITypeSafeId<Guid>
{
    ValueTask<TRoot?> GetAsync(TId id);
    ValueTask StoreAsync(TRoot aggregateRoot);
    ValueTask DeleteAsync(TId id);
}
