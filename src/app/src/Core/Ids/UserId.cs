namespace MsgnR.Server.Core.Ids;

/// <summary>
/// Strongly-typed identifier for a user entity.
/// </summary>
public readonly record struct UserId : ITypeSafeId<Guid>
{
    /// <summary>
    /// Initializes a new instance of the <see cref="UserId"/> struct.
    /// </summary>
    /// <param name="value">The underlying <see cref="Guid"/> value.</param>
    public UserId(Guid value) => Value = value;

    /// <summary>
    /// Gets the underlying identifier value.
    /// </summary>
    public Guid Value { get; init; }
}
