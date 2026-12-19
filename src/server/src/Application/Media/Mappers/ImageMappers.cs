using MessageR.Server.Domain.Image;
using MessengeR.Server.Services.Media.DTOs;

namespace MessengeR.Server.Services.Media.Mappers;

public static class ImageMappers
{
    
    extension<TId>(IImageReadModel<TId> readModelBase)
        where TId : IImageId
    {
        public ImageQueryResponseDto<TId> ToDto() =>
            new(
                Id: readModelBase.Id,
                Url: readModelBase.Url,
                AltText: readModelBase.AltText,
                Description: readModelBase.Description
            );
    }

    extension<TId>(IEnumerable<IImageReadModel<TId>> readModels)
        where TId : IImageId
    {
        public IEnumerable<ImageQueryResponseDto<TId>> ToDtos() =>
            readModels.Select(rm => rm.ToDto());
    }
}