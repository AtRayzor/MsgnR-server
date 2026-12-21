namespace MsgnR.Server.Core.Values;

public readonly record struct SessionIdentifier(string Value) : ISimpleValue<string>;
