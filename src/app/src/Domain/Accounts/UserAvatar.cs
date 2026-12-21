using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Image;

namespace MsgnR.Server.Domain.Accounts;

public sealed record UserAvatar(
    UserAvatarId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageEntityBase<UserAvatarId>(Id, FileHandle, Url, AltText, Description);
