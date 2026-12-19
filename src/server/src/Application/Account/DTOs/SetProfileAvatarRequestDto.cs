using Mediator;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Media.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record SetProfileAvatarRequestDto(UserAccountId AccountId, NewImageDto Image) : IRequest<UseCaseResult<Unit>>;
