using MessageR.Server.Api.Models.Accounts;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Account.DTOs;

namespace MessageR.Server.Api.Mappers.Accounts;

public static class CreateUserProfileMappers
{
    extension(CreateProfileEndpointRequestModel endpointRequestModel)
    {
        public CreateProfileRequestDto ToDto()
        {
            if (
                endpointRequestModel
                is not {
                    AccountId: { } accountId,
                    Body:
                    {
                        GivenName: { } givenName,
                        FamilyName: { } familyName,
                        DisplayName: { } displayName,
                        Birthdate: { } birthdate,
                        PhoneNumber: var phoneNumber
                    }
                }
            )
            {
                throw new ArgumentException();
            }

            return new CreateProfileRequestDto(
                UserAccountId.FromBase64(accountId),
                new Name(givenName, familyName),
                DisplayName.CreateValue(displayName),
                Birthdate.Parse(birthdate),
                phoneNumber is not null ? PhoneNumber.Parse(phoneNumber) : null
            );
        }
    }
}
