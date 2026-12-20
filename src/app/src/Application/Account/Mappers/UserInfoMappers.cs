using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Accounts.Specs;
using MessengeR.Server.Services.Account.DTOs;
using MessengeR.Server.Services.Media.Mappers;

namespace MessengeR.Server.Services.Account.Mappers;

public static class UserInfoMappers
{
    extension(UserInfoReadModel readModel)
    {
        public NewUserInfoQueryResponseDto ToDto()
        {
            var statuses = readModel.GetStatuses();

            return new NewUserInfoQueryResponseDto(
                AccountId: readModel.Id,
                ResourceId: readModel.ResourceId,
                AddressBookId: readModel.AddressBookId,
                ProfileId: readModel.ProfileId,
                FallbackColor: readModel.FallbackColor,
                Email: readModel.Email,
                Name: readModel.Name,
                DisplayName: readModel.DisplayName,
                PhoneNumber: readModel.PhoneNumber,
                Birthdate: readModel.Birthdate,
                EmailStatus: statuses.EmailStatus,
                AccountStatus: statuses.AccountStatus,
                AvatarPhoto: readModel.AvatarPhoto?.ToDto(),
                CreatedAt: readModel.CreatedAt
            );
        }
    }

    extension(UpdatedUserInfoReadModel readModel)
    {
        public UpdatedUserInfoQueryResponseDto ToDto()
        {
            var statuses = readModel.GetStatuses();

            return new UpdatedUserInfoQueryResponseDto(
                ResourceId: readModel.Id,
                Email: readModel.Email,
                Name: readModel.Name,
                DisplayName: readModel.DisplayName,
                PhoneNumber: readModel.PhoneNumber,
                UpdatedAt: readModel.UpdatedAt,
                AccountStatus: statuses.AccountStatus,
                EmailStatus: statuses.EmailStatus
            );
        }
    }
}
