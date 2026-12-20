using MessageR.Server.Domain.Accounts;

namespace MessengeR.Server.Services.Account.DTOs;

public record RegisterInstallationRequestDto(
    UserAccountId AccountId,
    AppInstallationClientId InstallationId
) : IUseCaseRequest;
