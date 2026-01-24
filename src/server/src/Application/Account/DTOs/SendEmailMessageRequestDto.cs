using Mediator;
using MessageR.Server.Core.Values;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public readonly record struct SendEmailMessageRequestDto(Email Email, AccountEmailMessageKind Kind)
    : IRequest<UseCaseResult<Unit>>;
