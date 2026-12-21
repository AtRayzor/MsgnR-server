using MsgnR.Server.Api.Models.Media;

namespace MsgnR.Server.Api.Models.Conversations;

public record GroupMemberQueryResponse(
    string Id,
    string ResourceId,
    string AddressBookId,
    string DisplayName,
    string GivenName,
    string FamilyName,
    string FallbackColor,
    string Email,
    string? PhoneNumber,
    ImageQueryResponse? AvatarPhoto
);
