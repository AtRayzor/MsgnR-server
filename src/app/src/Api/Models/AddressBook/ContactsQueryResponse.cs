using MsgnR.Server.Api.Models.Media;

namespace MsgnR.Server.Api.Models.AddressBook;

public record ContactsQueryResponse(
    string Id,
    string ResourceId,
    string AddressBookId,
    string DisplayName,
    string GivenName,
    string FamilyName,
    string Email,
    string? PhoneNumber,
    string FallbackColor,
    ImageQueryResponse? AvatarPhoto
);
