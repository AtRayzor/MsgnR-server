using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.Accounts;

public sealed record UserAvatarReadModel(
    UserAvatarId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageReadModelBase<UserAvatarId>(Id, FileHandle, Url, AltText, Description);