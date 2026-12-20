using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class SignOutMappers
{
    extension(SignOutRequest request)
    {
        public SignOutRequestDto ToDto() =>
            new(UserAccountId.FromBase64(request.AccountId));
    }
}