using MessageR.Server.Core.PersistenceModels;

namespace MessageR.Server.Domain.Shared;

public sealed record SyncTimeStamps(
    DateTimeOffset CreatedAt,
    DateTimeOffset? UpdatedAt = null,
    DateTimeOffset? SoftDeletedAt = null
);

public static class SyncTimeStampsFactory
{
    extension<TId>(ISyncablePersistenceModel<TId> persistenceModel)
        where TId : notnull
    {
        public static SyncTimeStamps New(DateTimeOffset createdAt) => new(createdAt);

        public SyncTimeStamps GetSyncTimeStamps() =>
            new(
                persistenceModel.ResourceCreatedAt,
                persistenceModel.ResourceUpdatedAt,
                persistenceModel.ResourceDeletedAt
            );
    }
}
