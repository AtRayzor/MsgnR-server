namespace MessageR.Server.Core.Values;

public readonly record struct SecurityToken(string Value) : ISimpleValue<string>;
