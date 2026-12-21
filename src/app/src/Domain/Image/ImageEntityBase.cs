using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Abstractions;

namespace MsgnR.Server.Domain.Image;

public closed record ImageEntityBase<TId>(
    TId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : IEntity<TId>
    where TId : IImageId
{
    public MimeType MimeType { get; } = FileHandle.GetMimeType();
}
