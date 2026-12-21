using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Services.Account.DTOs;

public record AccountPreferencesQueryDto(UserAccountId AccountId)
    : IUseCaseQuery<AccountPreferencesQueryResponseDto>;
