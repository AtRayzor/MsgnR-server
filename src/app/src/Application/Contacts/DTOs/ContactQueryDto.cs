using MessageR.Server.Domain.AddressBook;

namespace MessengeR.Server.Services.Contacts.DTOs;

public sealed record ContactQueryDto(AddressBookId AddressBookId, ContactId ContactId)
    : IUseCaseQuery<ContactQueryResponseDto>;
