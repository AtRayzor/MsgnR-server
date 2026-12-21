using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Image;

namespace MsgnR.Server.Domain.Messages;

public sealed record MessageImageReadModel(
    MessageImageId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageReadModelBase<MessageImageId>(Id, FileHandle, Url, AltText, Description);
