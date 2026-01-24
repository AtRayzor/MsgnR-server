namespace MessageR.Server.Core.Values;

public readonly record struct Email(string Value) : ISimpleValue<string>;
