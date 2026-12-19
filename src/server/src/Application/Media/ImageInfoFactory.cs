using MessageR.Server.Core;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Image;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Account.Services;
using MessengeR.Server.Services.Media.DTOs;
using Microsoft.Extensions.DependencyInjection;

namespace MessengeR.Server.Services.Media;

/*internal sealed class ImageInfoFactory(IServiceProvider serviceProvider)
{
    public async Task<ImageInfo?> Create(
        ImageOwnerResourceId resourceId,
        string url,
        UploadImageRequestDtoBase dto
    )
    {

        var imageId = dto switch
        {
            UploadNewImageRequestDto => ImageId.New(),
            UploadUpdatedImageRequestDto updated => updated.Id
        };

        if (resourceId is AccountResourceId acc)
        {
            var worker = ActivatorUtilities
                .CreateInstance<UserAvatarImageInfoFactoryWorker>(
                    serviceProvider
                );
            var received = new ReceivedImageInfo(
                ResourceId: resourceId,
                ImageId: imageId,
                FileHandle: dto.FileHandle,
                AltText: dto.AltText,
                DescriptionText: dto.Description
            );
        }
        
    }


    private string GenerateDefaultAltText(UploadImageRequestDtoBase dto)
    {
        
    } 

}

internal abstract class ImageInfoFactoryWorker<TId, TAggRoot, TRepo>(
    IServiceProvider serviceProvider
) : ImageInfoFactoryWorker<TId, TId, TAggRoot, TRepo>(serviceProvider)
    where TId : ITypeSafeId<Guid>
    where TAggRoot : AggregateRoot<TId>
    where TRepo : IRepository<TAggRoot, TId>
{
    public async Task<ImageInfo?> Create(
        string url,
        ReceivedImageInfo<TId> received
    ) =>
        await Create(received.ResourceId, url, received);
}






internal abstract class ImageInfoFactoryWorker<TId, TRootId, TAggRoot, TRepo>(
    IServiceProvider serviceProvider
)
    where TId : ITypeSafeId<Guid>
    where TRootId : ITypeSafeId<Guid>
    where TAggRoot : AggregateRoot<TRootId>
    where TRepo : IRepository<TAggRoot, TRootId>
{
    public async Task<ImageInfo?> Create(
        TRootId rootId,
        string url,
        ReceivedImageInfo<TId> received
    )
    {
        var repository = serviceProvider.GetRequiredService<TRepo>();

        if (await repository.GetAsync(rootId) is not { } aggRoot)
        {
            return null;
        }

        var resolvedAltText = received.AltText is not
            { IsNullOrEmpty: false } at
            ? GenerateAltText(aggRoot)
            : at;
        var resolvedDescription = received.DescriptionText is not
            { IsNullOrEmpty: false } desc
            ? GenerateDescription(aggRoot)
            : desc;

        return new ImageInfo(
            Id: received.ImageId is { IsEmpty: false } iid
                ? iid
                : ImageId.New(),
            ResourceId: received.ResourceId,
            Url: MediaUrl.CreateValue(url),
            FileHandle: received.FileHandle,
            MimeType: received.FileHandle.GetMimeType(),
            AltText: resolvedAltText,
            Description: resolvedDescription
        );
    }

    protected abstract AltText GenerateAltText(TAggRoot aggRoot);
    protected abstract DescriptionText GenerateDescription(TAggRoot aggRoot);
}

internal sealed class UserAvatarImageInfoFactoryWorker(
    IServiceProvider serviceProvider
)
    : ImageInfoFactoryWorker<UserAccountId, UserAccount,
        IUserAccountRepository>(serviceProvider)
{
    protected override AltText GenerateAltText(UserAccount account)
    {
        var profile = account.Profile;
        ArgumentNullException.ThrowIfNull(profile);

        Span<char> buffer = stackalloc char[64];
        var builder = new StringBuilderLight(buffer);

        builder.Append(profile.Name.GivenName);
        builder.Append(' ');
        builder.Append(profile.Name.FamilyName);

        if (profile.Name.FamilyName is not [.., 's'])
        {
            builder.Append("'s");
        }
        else
        {
            builder.Append('\'');
        }

        builder.Append(' ');
        builder.Append("profile photo");

        return AltText.CreateValue(builder.ToString());
    }

    protected override DescriptionText GenerateDescription(UserAccount account)
    {
        var profile = account.Profile;
        ArgumentNullException.ThrowIfNull(profile);

        Span<char> buffer = stackalloc char[256];
        var builder = new StringBuilderLight(buffer);

        builder.Append("Profile photo for the user");
        builder.Append(' ');
        builder.Append(profile.Name.GivenName);
        builder.Append(' ');
        builder.Append(profile.Name.FamilyName);
        builder.Append('.');

        return DescriptionText.CreateValue(builder.ToString());
    }
}*/