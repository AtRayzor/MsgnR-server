using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Abstractions;

/// <summary>
/// Defines a base domain entity with a strongly-typed GUID identifier.
/// </summary>
public interface IEntity
{
    /// <summary>
    /// Gets the strongly-typed identifier of this entity.
    /// </summary>
    ITypeSafeId<Guid> Id { get; }
}

/// <summary>
/// Defines a domain entity with a strongly-typed identifier.
/// </summary>
public interface IEntity<out TId> : IEntity
    where TId : ITypeSafeId<Guid>
{
    /// <summary>
    /// Gets the unique identifier of this entity.
    /// </summary>
    new TId Id { get; }

    ITypeSafeId<Guid> IEntity.Id => Id;
}

/// <summary>
/// Defines a domain entity that can produce a copy of itself.
/// </summary>
public interface IEntity<out TSelf, out TId> : IEntity<TId>
    where TSelf : IEntity<TSelf, TId>
    where TId : ITypeSafeId<Guid>
{
    /// <summary>
    /// Creates a deep copy of this entity instance.
    /// </summary>
    internal TSelf Copy();
}
