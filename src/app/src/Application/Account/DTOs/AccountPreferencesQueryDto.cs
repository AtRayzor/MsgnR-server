using MessageR.Server.Domain.Accounts;

namespace MessengeR.Server.Services.Account.DTOs;

public record AccountPreferencesQueryDto(UserAccountId AccountId)
    : IUseCaseQuery<AccountPreferencesQueryResponseDto>;
