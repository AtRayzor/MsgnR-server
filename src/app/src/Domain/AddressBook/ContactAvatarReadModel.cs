using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Image;

namespace MsgnR.Server.Domain.AddressBook;

public sealed record ContactAvatarReadModel(
    ContactAvatarId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageReadModelBase<ContactAvatarId>(Id, FileHandle, Url, AltText, Description);
