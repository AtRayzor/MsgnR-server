using Mediator;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public sealed record UpdateCredentialsRequestDto(
    UserCredentialsId CredentialsId,
    Email? Email,
    Password? Password,
    Password? RepeatedPassword
) : IRequest<UseCaseResult<Unit>>;
