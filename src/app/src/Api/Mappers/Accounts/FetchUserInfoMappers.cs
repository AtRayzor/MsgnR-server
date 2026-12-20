using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class FetchUserInfoMappers
{
    extension(NewUserInfoQueryResponse)
    {
        public static NewUserInfoQueryResponse FromDto(NewUserInfoQueryResponseDto dto)
        {
            return new NewUserInfoQueryResponse(
                AccountId: dto.AccountId.ToBase64(),
                ResourceId: dto.ResourceId.ToBase64(),
                AddressBookId: dto.AddressBookId.ToBase64(),
                ProfileId: dto.ProfileId?.ToBase64(),
                Email: dto.Email.Value,
                FallbackColor: dto.FallbackColor.Value,
                GivenName: dto.Name?.GivenName,
                FamilyName: dto.Name?.FamilyName,
                DisplayName: dto.DisplayName?.Value,
                PhoneNumber: dto.PhoneNumber?.Format(),
                Birthdate: dto.Birthdate?.ToDateString(),
                AccountStatus: dto.AccountStatus,
                EmailStatus: dto.EmailStatus,
                AvatarPhoto: dto.AvatarPhoto?.ToResponse(),
                CreatedAt: dto.CreatedAt.ToUnixTimeMilliseconds()
            );
        }
    }
}
