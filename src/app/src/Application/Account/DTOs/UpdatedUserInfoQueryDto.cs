using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Services.Account.DTOs;

public sealed record UpdatedUserInfoQueryDto(UserAccountId AccountId)
    : IUseCaseQuery<UpdatedUserInfoQueryResponseDto>;
