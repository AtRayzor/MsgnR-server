using Mediator;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Media.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public sealed record SetProfileAvatarRequestDto(UserAccountId AccountId, NewImageDto Image)
    : IRequest<UseCaseResult<Unit>>;
