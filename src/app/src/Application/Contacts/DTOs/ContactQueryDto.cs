using MsgnR.Server.Domain.AddressBook;

namespace MsgnR.Server.Services.Contacts.DTOs;

public sealed record ContactQueryDto(AddressBookId AddressBookId, ContactId ContactId)
    : IUseCaseQuery<ContactQueryResponseDto>;
