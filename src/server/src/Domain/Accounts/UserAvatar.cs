using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.Accounts;

public sealed record UserAvatar(
    UserAvatarId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageEntityBase<UserAvatarId>(Id, FileHandle, Url, AltText, Description);