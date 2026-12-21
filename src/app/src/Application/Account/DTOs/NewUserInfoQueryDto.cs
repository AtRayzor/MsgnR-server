using Mediator;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public sealed record NewUserInfoQueryDto(UserAccountId AccountId, AppInstallationClientId ClientId)
    : IRequest<UseCaseResult<NewUserInfoQueryResponseDto>>;
