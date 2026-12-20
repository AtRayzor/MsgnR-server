using Mediator;
using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record RefreshTokensRequestDto(
    AppInstallationClientId ClientId,
    SecurityToken RefreshToken
)
    : IRequest<UseCaseResult<RefreshTokensResponseDto>>;

public sealed record RefreshTokensResponseDto(
    SecurityToken AccessToken,
    SecurityToken RefreshToken
);