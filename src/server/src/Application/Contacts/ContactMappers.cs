using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Contacts.DTOs;
using MessengeR.Server.Services.Media.Mappers;

namespace MessengeR.Server.Services.Contacts;

public static class ContactMappers
{
    extension(UserContactReadModel readModel)
    {
        public ContactQueryResponseDto ToDto() =>
            new(
                Id: readModel.Id,
                ResourceId: readModel.ResourceId,
                AddressBookId: readModel.AddressBookId,
                Name: readModel.Name,
                DisplayName: readModel.DisplayName,
                Email: readModel.Email,
                FallbackColor: readModel.FallbackColor,
                AvatarImage: readModel.AvatarImage?.ToDto(),
                PhoneNumber: readModel.PhoneNumber
            );
    }

    extension(IEnumerable<UserContactReadModel> readModels)
    {
        public IEnumerable<ContactQueryResponseDto> ToDtos() => readModels.Select(rm => rm.ToDto());
    }
}
