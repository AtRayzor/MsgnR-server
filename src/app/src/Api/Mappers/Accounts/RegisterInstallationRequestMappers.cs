using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Installation;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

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
