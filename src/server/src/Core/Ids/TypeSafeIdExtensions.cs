namespace MessageR.Server.Core;

/// <summary>
/// Extension methods for working with type-safe identifiers.
/// </summary>
public static class TypeSafeIdExtensions
{
    /// <summary>
    /// Provides factory methods for creating identifiers with arbitrary underlying value types.
    /// </summary>
    extension<TId, TValue>(TId)
        where TId : ITypeSafeId<TValue>, new()
        where TValue : struct
    {
        /// <summary>
        /// Creates a new identifier instance with the specified underlying value.
        /// </summary>
        /// <param name="value">The underlying value to wrap.</param>
        /// <returns>A new identifier instance with <paramref name="value"/> assigned.</returns>
        public static TId Create(TValue value) => new() { Value = value };

        public static TId? CreateOrNull(TValue? value) =>
            value is not null ? new TId { Value = value.Value } : default;
    }

    /// <summary>
    /// Provides factory methods for creating identifiers whose underlying value is a <see cref="Guid"/>.
    /// </summary>
    extension<TId>(TId)
        where TId : ITypeSafeId<Guid>, new()
    {
        /// <summary>
        /// Creates a new identifier instance with a newly generated <see cref="Guid"/> value.
        /// </summary>
        /// <returns>A new identifier instance.</returns>
        public static TId New() => new() { Value = Guid.NewGuid() };
    }
}
