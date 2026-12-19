using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

internal class ImageConfig : TableConfigBase<Image, Guid>
{
    protected override void ConfigureModel(EntityTypeBuilder<Image> builder)
    {
        builder.Property(e => e.FileName).HasMaxLength(128);
        builder.Property(e => e.Extension).HasMaxLength(10);
        builder.Property(e => e.MimeType).HasMaxLength(20);
        builder.Property(e => e.Url).HasMaxLength(512);
        builder.Property(e => e.Description).HasMaxLength(2048);

        builder
            .HasOne(e => e.Message)
            .WithMany(e => e.Photos)
            .HasForeignKey(e => e.MessageId)
            .OnDelete(DeleteBehavior.Cascade);

        builder
            .HasOne(e => e.Account)
            .WithOne(e => e.ProfilePhoto)
            .HasForeignKey<Image>(e => e.AccountId)
            .OnDelete(DeleteBehavior.Cascade);

        builder
            .HasOne(e => e.Conversation)
            .WithOne(e => e.DisplayPhoto)
            .HasForeignKey<Image>(e => e.ConversationId)
            .OnDelete(DeleteBehavior.Cascade);
    }
}
