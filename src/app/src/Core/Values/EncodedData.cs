namespace MessageR.Server.Core.Values;


public readonly record struct Base64EncodedData(string Value) : ISimpleValue<string>;