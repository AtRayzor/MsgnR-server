using Mediator;
using MessageR.Server.Core.Values;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record UpdateEmailVarificationRequestDto(Email Email) : IRequest<UseCaseResult<Unit>>;
