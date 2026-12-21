using MsgnR.Server.Core.Ids;
using MsgnR.Server.Domain.Abstractions;

namespace MsgnR.Server.Domain;

public interface IBulkRepository<TRoot, in TId> : IRepository<TRoot, TId>
    where TRoot : AggregateRoot<TId>
    where TId : ITypeSafeId<Guid>
{
    ValueTask<IEnumerable<TRoot>> GetAllAsync();
    ValueTask<IEnumerable<TRoot>> GetAllAsync(IEnumerable<TId> ids);
    ValueTask<IEnumerable<TRoot>> GetAfter(DateTimeOffset afterTime);
    ValueTask StoreAllAsync(IEnumerable<TRoot> roots);
    ValueTask DeleteAll(IEnumerable<TId> ids);
}
