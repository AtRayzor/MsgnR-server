using Mediator;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record CreateProfileCommandDto(
    UserAccountId Id,
    UserProfileId ProfileId,
    Name Name,
    DisplayName DisplayName,
    Birthdate Birthdate,
    PhoneNumber? PhoneNumber
) : IRequest<UseCaseResult<CreateProfileResponseDto>>;
