using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Image;

namespace MsgnR.Server.Domain.Accounts;

public readonly record struct GroupDisplayImageId(Guid Value) : IImageId;

public sealed record GroupDisplayImage(
    GroupDisplayImageId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : ImageEntityBase<GroupDisplayImageId>(Id, FileHandle, Url, AltText, Description);
