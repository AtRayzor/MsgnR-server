using Mediator;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public sealed record SignOutRequestDto(UserAccountId AccountId) : IRequest<UseCaseResult<Unit>>;
