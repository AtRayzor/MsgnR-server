using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

public static class SignOutMappers
{
    extension(SignOutRequest request)
    {
        public SignOutRequestDto ToDto() => new(UserAccountId.FromBase64(request.AccountId));
    }
}
