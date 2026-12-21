using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

public static class UpdateUserInfoQueryMappers
{
    extension(UpdateUserInfosQuery model)
    {
        public UpdatedUserInfoQueryDto ToDto() => new(UserAccountId.FromBase64(model.AccountId));
    }

    extension(UpdatedUserInfoQueryResponse)
    {
        public static UpdatedUserInfoQueryResponse FromDto(UpdatedUserInfoQueryResponseDto dto) =>
            new(
                ResourceId: dto.ResourceId.ToBase64(),
                Email: dto.Email.Value,
                GivenName: dto.Name.GivenName,
                FamilyName: dto.Name.FamilyName,
                DisplayName: dto.DisplayName.Value,
                PhoneNumber: dto.PhoneNumber.Format(),
                UpdatedAt: dto.UpdatedAt.ToUnixTimeMilliseconds(),
                AccountStatus: dto.AccountStatus,
                EmailStatus: dto.EmailStatus
            );
    }
}
