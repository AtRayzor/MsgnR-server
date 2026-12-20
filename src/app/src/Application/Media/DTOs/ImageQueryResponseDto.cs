using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Image;

namespace MessengeR.Server.Services.Media.DTOs;

public sealed record ImageQueryResponseDto<TId>(
    TId Id,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) where TId : IImageId;