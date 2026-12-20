using Mediator;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record UpdateCredentialsRequestDto(
    UserCredentialsId CredentialsId,
    Email? Email,
    Password? Password,
    Password? RepeatedPassword
) : IRequest<UseCaseResult<Unit>>;
