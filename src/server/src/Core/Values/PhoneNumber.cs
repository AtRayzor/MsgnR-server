namespace MessageR.Server.Core.Values;

public sealed record PhoneNumber(string CountryCode, string? AreaCode, string SubscriberNumber);
