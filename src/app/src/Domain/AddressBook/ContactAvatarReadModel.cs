using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.AddressBook;

public sealed record ContactAvatarReadModel(
    ContactAvatarId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageReadModelBase<ContactAvatarId>(
    Id,
    FileHandle,
    Url,
    AltText,
    Description
);