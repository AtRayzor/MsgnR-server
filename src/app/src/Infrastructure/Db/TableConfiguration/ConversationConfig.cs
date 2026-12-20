using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

public class ConversationConfig : TableConfigBase<Conversation, Guid>
{
    protected override void ConfigureModel(EntityTypeBuilder<Conversation> builder)
    {
        builder.HasIndex(e => e.GroupId).IsUnique();
        builder.ConfigureClientId();
        builder.Property(e => e.FallbackColor).HasMaxLength(9);
        builder
            .HasMany(e => e.MemberAccounts)
            .WithMany(e => e.Conversations)
            .UsingEntity<AccountConversation>(BuildIntermediateModelConfig);
    }

    private static void BuildIntermediateModelConfig(EntityTypeBuilder<AccountConversation> builder)
    {
        builder.HasKey(e => e.Id);
        builder.ConfigureClientId();
        builder.Property(e => e.Id).ValueGeneratedOnAdd();
        builder.HasIndex(e => new { e.AccountResourceId, e.ConversationId }).IsUnique();
        builder
            .Property(e => e.CreatedAt)
            .HasDefaultValueSql("CURRENT_TIMESTAMP")
            .ValueGeneratedOnAdd()
            .HasTimeStampWithoutTimeZoneColumType();
        builder
            .Property(e => e.UpdatedAt)
            .HasDefaultValueSql("CURRENT_TIMESTAMP")
            .ValueGeneratedOnAdd()
            .HasTimeStampWithoutTimeZoneColumType();
        builder.Property(e => e.DeletedAt).HasTimeStampWithoutTimeZoneColumType();
        builder
            .HasOne(e => e.Account)
            .WithMany(e => e.Memberships)
            .HasPrincipalKey(e => e.PublicId)
            .HasForeignKey(e => e.AccountResourceId)
            .OnDelete(DeleteBehavior.Cascade);
        builder
            .HasOne(e => e.Conversation)
            .WithMany(e => e.Memberships)
            .HasForeignKey(e => e.ConversationId)
            .OnDelete(DeleteBehavior.Cascade);
    }
}
