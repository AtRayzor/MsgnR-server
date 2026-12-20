using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class CreateUserProfileMappers
{
    extension(UpdateProfileCommand command)
    {
        public UpdateProfileDto ToUpdateDto() =>
            new(
                Id: UserAccountId.FromBase64(command.AccountId),
                Name: Name.CreateOrNull(command.Payload.GivenName, command.Payload.FamilyName),
                DisplayName: DisplayName.CreateValueOrNull(command.Payload.DisplayName),
                Birthdate: Birthdate.ParseOrNull(command.Payload.Birthdate),
                PhoneNumber: PhoneNumber.ParseOrNull(command.Payload.PhoneNumber)
            );
    }

    extension(CreateProfileCommand command)
    {
        public CreateProfileCommandDto ToCreateDto()
        {
            return new CreateProfileCommandDto(
                UserAccountId.FromBase64(command.AccountId),
                UserProfileId.FromBase64(command.Payload.ProfileId),
                new Name(command.Payload.GivenName, command.Payload.FamilyName),
                DisplayName.CreateValue(command.Payload.DisplayName),
                Birthdate.Parse(command.Payload.Birthdate),
                PhoneNumber.ParseOrNull(command.Payload.PhoneNumber)
            );
        }
    }
}
