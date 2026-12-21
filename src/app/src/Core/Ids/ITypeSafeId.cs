namespace MsgnR.Server.Core.Ids;

/// <summary>
/// Marker interface for type-safe identifier types.
/// </summary>
public interface ITypeSafeId;

/// <summary>
/// Defines the contract for a type-safe identifier that wraps an underlying value.
/// </summary>
/// <typeparam name="TValue">The underlying value type of the identifier.</typeparam>
public interface ITypeSafeId<TValue>
    where TValue : notnull
{
    /// <summary>
    /// Gets or initializes the underlying value for the identifier.
    /// </summary>
    TValue Value { get; init; }
}
