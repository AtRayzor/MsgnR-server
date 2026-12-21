using Mediator;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public sealed record CheckForUserByEmailRequestDto(Email Email) : IRequest<UseCaseResult<Unit>>;
