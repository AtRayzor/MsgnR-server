using MsgnR.Server.Core.Values.Media;

namespace MsgnR.Server.Services.Media.DTOs;

public record NewImageDto(
    FileHandle FileHandle,
    AltText AltText,
    DescriptionText Description,
    ImageData Data
);
