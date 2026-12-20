namespace MessageR.Server.Core;

public readonly record struct IdempotencyId(string Value) : ITypeSafeId<string>;
