using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

internal class MessageConfig : TableConfigBase<Message, Guid>
{
    protected override void ConfigureModel(EntityTypeBuilder<Message> builder)
    {
        builder.Property(e => e.Text).HasMaxLength(4096);

        builder.HasOne(e => e.SenderAccount).WithMany().HasForeignKey(e => e.SenderAccountId);
        builder
            .HasOne(e => e.Conversation)
            .WithMany(e => e.Messages)
            .HasForeignKey(e => e.ConversationId);
    }
}
