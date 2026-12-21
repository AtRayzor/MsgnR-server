using MsgnR.Server.Api.Models.Media;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Image;
using MsgnR.Server.Services.Media.DTOs;

namespace MsgnR.Server.Api.Mappers;

public static class ImageMappers
{
    extension<TId>(ImageQueryResponseDto<TId> dto)
        where TId : struct, IImageId
    {
        public ImageQueryResponse ToResponse() =>
            new(
                Id: dto.Id.ToBase64(),
                Url: dto.Url.Value,
                AltText: dto.AltText.Value,
                Description: dto.Description.Value
            );
    }

    extension<TId>(UploadImageRequest<UploadImageRequestParams.New> newUploadRequest)
        where TId : ITypeSafeId<Guid>, new()
    {
        public UploadNewImageRequestDto<TId> ToDto() =>
            new(
                Base64Encoding.ConvertFromBase64Id<TId>(newUploadRequest.Params.OwningResourceId),
                FileHandle.Parse(newUploadRequest.Payload.FileName),
                AltText.CreateValueOrNull(newUploadRequest.Payload.AltText),
                DescriptionText.CreateValueOrNull(newUploadRequest.Payload.Description),
                ImageData.FromString(newUploadRequest.Payload.Data)
            );
    }

    extension<TId>(UploadImageRequest<UploadImageRequestParams.Updated> uploadImageRequest)
        where TId : IImageId, new()
    {
        public UploadUpdatedImageRequestDto<TId> ToDto() =>
            new(
                Base64Encoding.ConvertFromBase64Id<TId>(uploadImageRequest.Params.Id),
                FileHandle.Parse(uploadImageRequest.Payload.FileName),
                AltText.CreateValueOrNull(uploadImageRequest.Payload.AltText),
                DescriptionText.CreateValueOrNull(uploadImageRequest.Payload.Description),
                ImageData.FromString(uploadImageRequest.Payload.Data)
            );
    }

    extension(UploadImageResponseDto dto)
    {
        public ImageUploadEndpointResponseModel FromDto() => new(dto.Url.Value);
    }
}
