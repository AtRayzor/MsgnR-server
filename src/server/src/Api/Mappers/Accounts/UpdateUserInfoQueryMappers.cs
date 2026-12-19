using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Media.Mappers;

namespace MessageR.Server.Api.Mappers.Accounts;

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
