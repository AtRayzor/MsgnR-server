using MessageR.Server.Domain.Image;
using MessageR.Server.Infrastructure.Db;
using MessageR.Server.Infrastructure.Extensions.Upsert;
using Image = MessageR.Server.Core.PersistenceModels.Image;

namespace MessageR.Server.Infrastructure.Repositories;

internal sealed class ImageRepository<TEntity, TId>(MessageRDbContext dbContext)
    where TId : IImageId
    where TEntity : ImageEntityBase<TId>
{
    public async Task StoreImageInfoAsync(TEntity entity)
    {
        var dbEntity = BuildDbEntity(entity);

        await dbContext.Images.AddOrUpdateAsync(
            dbEntity,
            opt =>
                opt
                    .ExcludeFromAdd(e => new { e.CreatedAt, e.UpdatedAt })
                    .ExcludeFromUpdate(e => new
                        {
                            e.Id,
                            e.CreatedAt,
                            e.UpdatedAt,
                            e.AccountId,
                            e.ConversationId,
                            e.MessageId,
                        }
                    )
        );
    }

    private Image BuildDbEntity(TEntity domainEntity) => new()
    {
        Id = domainEntity.Id.Value,
        FileName = domainEntity.FileHandle.Name,
        Extension = domainEntity.FileHandle.Extension,
        MimeType = domainEntity.MimeType.Value,
        Url = domainEntity.Url.Value,
        AltText = domainEntity.AltText.Value,
        Description = domainEntity.Description.Value,
    };
}