using Mediator;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record SignOutRequestDto(UserAccountId AccountId) : IRequest<UseCaseResult<Unit>>;
