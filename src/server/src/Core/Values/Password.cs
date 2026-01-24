namespace MessageR.Server.Core.Values;

public readonly record struct Password(string Value) : ISimpleValue<string>;
