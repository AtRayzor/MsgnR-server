using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Abstractions;

/// <summary>
/// Base class for aggregate roots with a strongly-typed identifier.
/// </summary>
/// <typeparam name="TId">The aggregate identifier type.</typeparam>
public abstract class AggregateRoot<TId>(TId id) : IEntity<TId>
    where TId : ITypeSafeId<Guid>
{
    /// <summary>
    /// Gets the unique identifier for this aggregate.
    /// </summary>
    public virtual TId Id { get; private set; } = id;

    public virtual void SetId(TId id) => Id = id;
}

/// <summary>
/// Base class for aggregate roots that can produce a copy of themselves.
/// </summary>
/// <typeparam name="TSelf">The concrete aggregate type.</typeparam>
/// <typeparam name="TId">The identifier type.</typeparam>
public abstract class AggregateRoot<TSelf, TId>(TId id)
    : AggregateRoot<TId>(id),
        IEntity<TSelf, TId>
    where TSelf : AggregateRoot<TSelf, TId>
    where TId : ITypeSafeId<Guid>
{
    /// <summary>
    /// Creates a copy of this aggregate instance.
    /// </summary>
    public abstract TSelf Copy();
}
