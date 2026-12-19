using Mediator;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Media.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Media.UseCases;

/*internal sealed class ImageUploadRequestHandler(
    IImageService service,
    IImageRepository repository,
    ImageInfoFactory infoFactory
) : IUseCaseRequestHandler<UploadNewImageRequestDto,
    UseCaseResult<UploadImageResponseDto>>
{
    public async ValueTask<UseCaseResult<UploadImageResponseDto>> Handle(
        UploadNewImageRequestDto request,
        CancellationToken cancellationToken
    )
    {
        return request switch
        {
            UploadNewImageRequestDto uploadNewImageRequestDto =>
                await UploadNewImageAsync(uploadNewImageRequestDto),
            UploadUpdatedImageRequestDto uploadUpdatedImageRequestDto =>,
        };

        var mimeType = request.FileHandle.GetMimeType();

        try
        {
            if (await service.PutImage(
                    key,
                    request.Data.Value,
                    mimeType.Value
                ) is not { } url)
            {
                return UseCaseResult.Failure<UploadImageResponseDto>("");
            }

            if (await infoFactory.Create(url, request) is not { } imageInfo)
            {
                return UseCaseResult.Failure<UploadImageResponseDto>(
                    "The alt text and description could not be generated.",
                    statusCode: 500
                );
            }

            await repository.SaveImageInfoAsync(imageInfo);

            return UseCaseResult.Success(
                new UploadImageResponseDto(MediaUrl.CreateValue(url))
            );
        }
        catch (Exception)
        {
            return UseCaseResult.Failure<UploadImageResponseDto>(
                "",
                statusCode: 500
            );
        }
    }

    private async ValueTask<UseCaseResult<Unit>> UploadImage(
        UploadImageRequestDto dto,
        string key
    )
    {
        try
        {
            if (await service.PutImage(
                    key,
                    dto.Data.Value,
                    dto.FileHandle.GetMimeType().Value
                ) is not { } url)
            {
                return UseCaseResult.Failure("");
            }

            
            var imageInfo =
            

            await repository.SaveImageInfoAsync(imageInfo);

            return UseCaseResult.Success();
    }
    
    private async ValueTask<UseCaseResult<UploadImageResponseDto>>
        UploadNewImageAsync(UploadNewImageRequestDto dto)
    {
        if (
            GenerateKey(dto.ResourceId, dto.FileHandle.Extension)
            is not { } key
        )
        {
            return UseCaseResult.Failure<UploadImageResponseDto>(
                "Invalid image type.",
                statusCode: 404
            );
        }
        
        var mimeType = dto.FileHandle.GetMimeType();
        

        throw new NotImplementedException();
    }

    private async ValueTask<UseCaseResult<UploadImageResponseDto>>
        UploadUpdatedImageAsync(UploadNewImageRequestDto dto)
    {
        throw new NotImplementedException();
    }

    private string? GenerateKey(ImageOwnerResourceId resourceId, string ext)
    {
        var (resourceType, base64Id) =
            resourceId switch
            {
                AccountResourceId accountResourceId => ("avatars",
                    accountResourceId.ToString()),
                GroupId groupId => ("groups", groupId.ToBase64()),
                MessageId messageId => ("messages", messageId.ToBase64()),
            };

        Span<char> buffer = stackalloc char[128];
        var builder = new StringBuilderLight(buffer);

        builder.Append(resourceType);
        builder.Append('/');
        builder.Append(base64Id);
        builder.Append('.');
        builder.Append(ext);

        return builder.ToString();
    }

    private static AltText GenerateDefaultAltText(ImageUploadType type) =>
        type switch
        {
            ImageUploadType.UserAvatar => AltText.CreateValue(
                "Profile photo for user {displayName}"
            ),
            ImageUploadType.GroupDisplay => AltText.CreateValue(
                "Display photo for the {groupName} chat group"
            ),
            ImageUploadType.MessageContent => AltText.CreateValue(
                "Image {index} for the message sent at {time}."
            ),
            _ => throw new ArgumentOutOfRangeException(nameof(type)),
        };
}*/