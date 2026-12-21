namespace MsgnR.Server.Core.Values;

public readonly record struct JsonContent(string Value) : ISimpleValue<string>;
