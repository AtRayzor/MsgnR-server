using MsgnR.Server.Core.Values;

namespace MsgnR.Server.Services.Contacts.DTOs;

public readonly record struct MatchContactsQueryItem(
    PhoneNumber? Number,
    Email? Email,
    ContactDisplayName? DisplayName
) { }

public record MatchContactsQueryDto(MatchContactsQueryItem[] Items)
    : IUseCaseQuery<IEnumerable<ContactQueryResponseDto>>;
