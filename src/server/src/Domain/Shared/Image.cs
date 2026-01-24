using MessageR.Server.Core;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Shared;

public readonly record struct ImageId(Guid Value) : ITypeSafeId<Guid>;

public sealed record Image(
    ImageId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : IEntity<ImageId>;
