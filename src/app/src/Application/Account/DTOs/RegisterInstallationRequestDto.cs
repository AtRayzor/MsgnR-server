using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Installation;

namespace MsgnR.Server.Services.Account.DTOs;

public record RegisterInstallationRequestDto(
    UserAccountId AccountId,
    AppInstallationClientId InstallationId
) : IUseCaseRequest;
