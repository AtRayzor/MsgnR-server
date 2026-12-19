using Mediator;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record NewUserInfoQueryDto(UserAccountId AccountId, AppInstallationClientId ClientId)
    : IRequest<UseCaseResult<NewUserInfoQueryResponseDto>>;
