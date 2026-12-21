namespace MsgnR.Server.Core.Ids;

public readonly record struct IdempotencyId(string Value) : ITypeSafeId<string>;
