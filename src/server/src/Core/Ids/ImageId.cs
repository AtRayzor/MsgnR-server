namespace MessageR.Server.Core;

/// <summary>
/// Type-safe identifier for an image resource.
/// </summary>
/// <param name="Value">The underlying <see cref="Guid"/> value.</param>
public readonly record struct ImageId(Guid Value) : ITypeSafeId<Guid>;
