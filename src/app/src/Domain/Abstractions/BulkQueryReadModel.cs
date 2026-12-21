using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Abstractions;

public interface IBulkQueryReadModel<TId> : IReadModel<TId>
    where TId : struct, ITypeSafeId<Guid>;

public closed record BulkQueryReadModel;
