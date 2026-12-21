using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.AddressBook;

namespace MsgnR.Server.Services.Contacts.DTOs;

public sealed record AddContactCommandResponseDto(
    ContactId ContactId,
    AddressBookId AddressBookId,
    AccountResourceId ResourceId
);
