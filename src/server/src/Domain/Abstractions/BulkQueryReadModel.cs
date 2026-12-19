using MessageR.Server.Core;

namespace MessageR.Server.Domain;

public interface IBulkQueryReadModel<TId> : IReadModel<TId>
    where TId : struct, ITypeSafeId<Guid>;

public closed record BulkQueryReadModel;
