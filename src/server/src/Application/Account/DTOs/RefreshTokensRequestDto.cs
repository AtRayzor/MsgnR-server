using Mediator;
using MessageR.Server.Core.Values;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record RefreshTokensRequestDto(SecurityToken RefreshToken)
    : IRequest<UseCaseResult<RefreshTokensResponseDto>>;

public sealed record RefreshTokensResponseDto(
    SecurityToken AccessToken,
    SecurityToken RefreshToken
);
