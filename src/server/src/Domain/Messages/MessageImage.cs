using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.Messages;

public sealed record MessageImage(
    MessageImageId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageEntityBase<MessageImageId>(Id, FileHandle, Url, AltText, Description);