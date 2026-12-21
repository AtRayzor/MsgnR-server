using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

public static class UpdateEmailVerificationMappers
{
    extension(UpdateEmailVerificationStatusRequest statusRequest)
    {
        public UpdateEmailVerificationStatusDto ToDto() =>
            new(
                AppInstallationClientId.CreateValue(statusRequest.ClientInstallationId),
                Email.CreateValue(statusRequest.Payload.Email),
                statusRequest.Payload.Status
            );
    }
}
