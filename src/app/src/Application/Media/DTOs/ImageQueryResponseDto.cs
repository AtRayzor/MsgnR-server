using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Image;

namespace MsgnR.Server.Services.Media.DTOs;

public sealed record ImageQueryResponseDto<TId>(
    TId Id,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
)
    where TId : IImageId;
