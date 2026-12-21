using MsgnR.Server.Api.Models.Accounts;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Account.DTOs;

namespace MsgnR.Server.Api.Mappers.Accounts;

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
