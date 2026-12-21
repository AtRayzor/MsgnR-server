using MsgnR.Server.Core.Accounts;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Services.Account.DTOs;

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
