using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record StorePreferencesCommandDto(
    UserAccountId AccountId,
    Base64EncodedData EncodedData
) : IUseCaseCommand;
