using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;

namespace MessengeR.Server.Services.Contacts.DTOs;

public readonly record struct MatchContactsQueryItem(
    PhoneNumber? Number,
    Email? Email,
    ContactDisplayName? DisplayName
) { }

public record MatchContactsQueryDto(MatchContactsQueryItem[] Items)
    : IUseCaseQuery<IEnumerable<ContactQueryResponseDto>>;
