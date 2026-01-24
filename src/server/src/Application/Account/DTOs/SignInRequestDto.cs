using Mediator;
using MessageR.Server.Core.Values;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record SignInRequestDto(Email Email, Password Password)
    : IRequest<UseCaseResult<SignInResponseDto>>;
