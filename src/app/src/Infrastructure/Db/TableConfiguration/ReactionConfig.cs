using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

public class ReactionConfig : TableConfigBase<Reaction, Guid>
{
    protected override void ConfigureModel(EntityTypeBuilder<Reaction> builder)
    {
        builder.Property(e => e.Emoji).IsRequired().HasMaxLength(3);

        builder.HasOne(r => r.Message).WithMany(m => m.Reactions).HasForeignKey(r => r.MessageId);
        builder
            .HasOne(r => r.ReactorAccount)
            .WithMany(a => a.MessageReactions)
            .HasPrincipalKey(a => a.PublicId)
            .HasForeignKey(r => r.ReactorAccountResourceId);
    }
}
