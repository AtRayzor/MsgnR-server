using Mediator;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public sealed record CreateProfileCommandDto(
    UserAccountId Id,
    UserProfileId ProfileId,
    Name Name,
    DisplayName DisplayName,
    Birthdate Birthdate,
    PhoneNumber? PhoneNumber
) : IRequest<UseCaseResult<CreateProfileResponseDto>>;
