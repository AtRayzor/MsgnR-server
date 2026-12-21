using Mediator;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public record UpdateProfileDto(
    UserAccountId Id,
    Name? Name,
    DisplayName? DisplayName,
    Birthdate? Birthdate,
    PhoneNumber? PhoneNumber
) : ICommand<UseCaseResult<Unit>>;
