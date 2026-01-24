namespace Fyxr.Server.Infrastructure.Extensions.Upsert;

/// <summary>
/// Provides configuration options for an add-or-update (upsert) operation
/// against an entity type. Use these options to control matching keys,
/// excluded columns, and conditional execution.
/// </summary>
/// <typeparam name="TEntity">The entity type being inserted or updated.</typeparam>
public sealed class AddOrUpdateOptions<TEntity>
    where TEntity : class
{
    /// <summary>
    /// Specifies the property or properties used to match an existing entity
    /// when performing an upsert operation.
    /// </summary>
    /// <param name="match">A selector for the key or keys to match on.</param>
    public AddOrUpdateOptions<TEntity> MatchOn(Func<TEntity, object> match) =>
        throw new NotSupportedException();

    /// <summary>
    /// Specifies properties that should be excluded from the INSERT portion
    /// of the upsert operation.
    /// </summary>
    /// <param name="exclude">A selector for the properties to exclude.</param>
    public AddOrUpdateOptions<TEntity> ExcludeFromAdd(
        Func<TEntity, object> exclude
    ) => throw new NotSupportedException();

    /// <summary>
    /// Specifies properties that should be excluded from the UPDATE portion
    /// of the upsert operation.
    /// </summary>
    /// <param name="exclude">A selector for the properties to exclude.</param>
    public AddOrUpdateOptions<TEntity> ExcludeFromUpdate(
        Func<TEntity, object> exclude
    ) => throw new NotSupportedException();

    /// <summary>
    /// Adds a predicate that must be satisfied for an INSERT to occur.
    /// </summary>
    /// <param name="predicate">The condition under which the insert is allowed.</param>
    public void InsertCondition(Predicate<TEntity> predicate) =>
        throw new NotSupportedException();

    /// <summary>
    /// Adds a predicate that must be satisfied for an UPDATE to occur.
    /// </summary>
    /// <param name="predicate">The condition under which the update is allowed.</param>
    public AddOrUpdateOptions<TEntity> UpdateCondition(
        Predicate<TEntity> predicate
    ) => throw new NotSupportedException();
}
