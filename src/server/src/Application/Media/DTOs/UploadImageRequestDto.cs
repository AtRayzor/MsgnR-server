using MessageR.Server.Core;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Image;

namespace MessengeR.Server.Services.Media.DTOs;

public closed record UploadImageRequestDto<TId>(
    TId ResourceOrImageId,
    FileHandle FileHandle,
    AltText? AltText,
    DescriptionText? Description,
    ImageData Data
) where TId : ITypeSafeId<Guid>;

public sealed record UploadNewImageRequestDto<TId>(
    TId OwnerResourceId,
    FileHandle FileHandle,
    AltText? AltText,
    DescriptionText? Description,
    ImageData Data
) : UploadImageRequestDto<TId>(
    OwnerResourceId,
    FileHandle,
    AltText,
    Description,
    Data
) where TId : ITypeSafeId<Guid>;

public sealed record UploadUpdatedImageRequestDto<TId>(
    TId Id,
    FileHandle FileHandle,
    AltText? AltText,
    DescriptionText? Description,
    ImageData Data
) : UploadImageRequestDto<TId>(Id, FileHandle, AltText, Description, Data)
    where TId : IImageId;