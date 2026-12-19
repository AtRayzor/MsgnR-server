using MessageR.Server.Domain.Accounts;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record UpdatedUserInfoQueryDto(UserAccountId AccountId)
    : IUseCaseQuery<UpdatedUserInfoQueryResponseDto>;
