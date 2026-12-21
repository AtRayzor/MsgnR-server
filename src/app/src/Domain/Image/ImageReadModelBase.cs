using MsgnR.Server.Core.Values.Media;

namespace MsgnR.Server.Domain.Image;

public interface IImageReadModel
{
    IImageId Id { get; }
    FileHandle FileHandle { get; }
    MediaUrl Url { get; }
    AltText AltText { get; }
    DescriptionText Description { get; }
}

public interface IImageReadModel<out TId> : IImageReadModel
    where TId : IImageId
{
    new TId Id { get; }

    IImageId IImageReadModel.Id => Id;
}

public closed record ImageReadModelBase<TId>(
    TId Id,
    FileHandle FileHandle,
    MediaUrl Url,
    AltText AltText,
    DescriptionText Description
) : IImageReadModel<TId>
    where TId : IImageId;
