using Mediator;
using MessageR.Server.Core.Values;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record ConfirmTokenRequestDto(AccountEmailMessageKind Kind, Email Email, string Code)
    : IRequest<UseCaseResult<Unit>>;
