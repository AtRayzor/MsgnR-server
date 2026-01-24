using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record SignInResponseDto(
    Email Email,
    SecurityToken AccessToken,
    SecurityToken RefreshToken,
    AccountStatus Status,
    EmailStatus EmailStatus,
    DisplayName? DisplayName
);
