using MessageR.Server.Core.Utils;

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
        where TId : struct, ITypeSafeId<TValue>
        where TValue : struct
    {
        /// <summary>
        /// Creates a new identifier instance with the specified underlying value.
        /// </summary>
        /// <param name="value">The underlying value to wrap.</param>
        /// <returns>A new identifier instance with <paramref name="value"/> assigned.</returns>
        public static TId Create(TValue value) => new() { Value = value };

        public static TId? CreateOrNull(TValue? value) =>
            value is not null ? new TId { Value = value.Value } : null;
    }

    extension<TValue>(TValue)
        where TValue : struct, ITypeSafeId<string>
    {
        public static TValue CreateFromString(string value) => new() { Value = value };
    }

    /// <summary>
    /// Provides factory methods for creating identifiers whose underlying value is a <see cref="Guid"/>.
    /// </summary>
    extension<TId>(TId)
        where TId : struct, ITypeSafeId<Guid>
    {
        /// <summary>
        /// Creates a new identifier instance with a newly generated <see cref="Guid"/> value.
        /// </summary>
        /// <returns>A new identifier instance.</returns>
        public static TId New() => new() { Value = Guid.NewGuid() };
    }

    extension<TId>(TId id)
        where TId : ITypeSafeId<Guid>
    {
        public bool IsEmpty => id.Value.IsEmpty;
    }
}
