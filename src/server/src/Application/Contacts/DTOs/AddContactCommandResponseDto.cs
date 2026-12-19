using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;

namespace MessengeR.Server.Services.Contacts.DTOs;

public sealed record AddContactCommandResponseDto(
    ContactId ContactId,
    AddressBookId AddressBookId,
    AccountResourceId ResourceId
);
