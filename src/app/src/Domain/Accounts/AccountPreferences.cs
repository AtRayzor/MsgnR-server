using MsgnR.Server.Core.Values;

namespace MsgnR.Server.Domain.Accounts;

public readonly record struct AccountPreferences(Base64EncodedData EncodedData);
