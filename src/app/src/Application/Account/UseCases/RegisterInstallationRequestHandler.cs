using Mediator;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Account.DTOs;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Account.UseCases;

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
