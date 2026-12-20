using Mediator;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Installation;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Account.UseCases;

public class RegisterInstallationRequestHandler(IAppInstallationRepository repository)
    : IUseCaseRequestHandler<RegisterInstallationRequestDto>
{
    public async ValueTask<UseCaseResult<Unit>> Handle(
        RegisterInstallationRequestDto request,
        CancellationToken cancellationToken
    )
    {
        var installation = AppInstallation.New(request.AccountId, request.InstallationId);

        await repository.StoreAsync(installation);

        return UseCaseResult.Success();
    }
}
