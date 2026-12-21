using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Services.Account.DTOs;

public sealed record StorePreferencesCommandDto(
    UserAccountId AccountId,
    Base64EncodedData EncodedData
) : IUseCaseCommand;
