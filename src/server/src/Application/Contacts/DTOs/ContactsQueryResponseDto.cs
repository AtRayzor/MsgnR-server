using MessageR.Server.Core.Values;
using MessageR.Server.Domain.AddressBook;

namespace MessengeR.Server.Services.Contacts.DTOs;

public record ContactsQueryResponseDto(UserContactId Id, DisplayName Name, Email Email);
