using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions;

namespace MsgnR.Server.Domain.Accounts;

public record UserProfile(
    UserProfileId Id,
    AccountUserId UserId,
    Email Email,
    Name Name,
    DisplayName DisplayName,
    Birthdate Birthdate,
    PhoneNumber? PhoneNumber,
    UserAvatar? AvatarPhoto = null
) : IEntity<UserProfileId>;
