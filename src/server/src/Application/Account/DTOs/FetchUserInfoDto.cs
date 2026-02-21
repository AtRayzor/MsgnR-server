using Mediator;
using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record FetchUserInfoRequestDto(UserAccountId AccountId)
    : IRequest<UseCaseResult<FetchUserInfoResponseDto>>;

public sealed record FetchUserInfoResponseDto(
    UserAccountId AccountId,
    AccountResourceId ResourceId,
    UserProfileId? ProfileId,
    Email Email,
    DisplayName? DisplayName,
    AccountStatus AccountStatus,
    EmailStatus EmailStatus
);
