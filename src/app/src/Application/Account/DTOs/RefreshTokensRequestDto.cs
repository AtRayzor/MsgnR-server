using Mediator;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.DTOs;

public sealed record RefreshTokensRequestDto(
    AppInstallationClientId ClientId,
    SecurityToken RefreshToken
) : IRequest<UseCaseResult<RefreshTokensResponseDto>>;

public sealed record RefreshTokensResponseDto(
    SecurityToken AccessToken,
    SecurityToken RefreshToken
);
