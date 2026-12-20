using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct GroupDisplayImageId(Guid Value) : IImageId;

public sealed record GroupDisplayImage(
    GroupDisplayImageId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageEntityBase<GroupDisplayImageId>(
    Id,
    FileHandle,
    Url,
    AltText,
    Description
);