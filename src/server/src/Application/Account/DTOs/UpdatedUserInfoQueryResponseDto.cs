using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record UpdatedUserInfoQueryResponseDto(
    AccountResourceId ResourceId,
    Email Email,
    Name Name,
    DisplayName DisplayName,
    PhoneNumber PhoneNumber,
    DateTimeOffset UpdatedAt,
    AccountStatus AccountStatus,
    EmailStatus EmailStatus
);
