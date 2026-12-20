using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class RegisterInstallationRequestMappers
{
    extension(RegisterInstallationRequest request)
    {
        public RegisterInstallationRequestDto ToDto() =>
            new(
                UserAccountId.FromBase64(request.AccountId),
                AppInstallationClientId.CreateValue(request.Params.Fid)
            );
    }
}
