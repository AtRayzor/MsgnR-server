using MessageR.Server.Core.Values;

namespace MessengeR.Server.Services.Media.DTOs;

public record NewImageDto(
    FileHandle FileHandle,
    AltText AltText,
    DescriptionText Description,
    ImageData Data
);
