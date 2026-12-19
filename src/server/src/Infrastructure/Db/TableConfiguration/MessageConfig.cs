using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

internal class MessageConfig : IdempotentTableConfigBase<Message, Guid>
{
    protected override void ConfigureModel(EntityTypeBuilder<Message> builder)
    {
        builder.Property(e => e.Text).HasMaxLength(4096);
        builder.ConfigureClientId();

        builder.HasOne(e => e.SenderAccount).WithMany().HasForeignKey(e => e.SenderAccountId);
        builder
            .HasOne(e => e.Conversation)
            .WithMany(e => e.Messages)
            .HasForeignKey(e => e.ConversationId)
            .OnDelete(DeleteBehavior.Cascade);

        builder.HasOne(e => e.Parent).WithMany(e => e.Comments).OnDelete(DeleteBehavior.Cascade);
    }
}
