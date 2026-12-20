using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.Messages;

public sealed record MessageImageReadModel(
    MessageImageId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageReadModelBase<MessageImageId>(
    Id,
    FileHandle,
    Url,
    AltText,
    Description
);