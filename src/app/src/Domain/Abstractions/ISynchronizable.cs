namespace MsgnR.Server.Domain.Abstractions;

public enum ResourceStatus
{
    Created,
    Deleted,
    Updated,
    None,
}

public interface ISynchronizable : IEntity
{
    ResourceStatus ResourceStatus { get; }
    DateTimeOffset ResourceCreatedAt { get; }
    DateTimeOffset? ResourceUpdatedAt { get; }
    DateTimeOffset? ResourceSoftDeletedAt { get; }
}
