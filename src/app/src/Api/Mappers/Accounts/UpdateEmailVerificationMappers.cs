using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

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
