using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct AccountPreferences(Base64EncodedData EncodedData);
