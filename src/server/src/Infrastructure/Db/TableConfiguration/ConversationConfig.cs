using Fyxr.Server.Infrastructure.Extensions.Upsert;
using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

public class ConversationConfig : TableConfigBase<Conversation, Guid>
{
    protected override void ConfigureModel(EntityTypeBuilder<Conversation> builder)
    {
        builder.HasIndex(e => e.GroupId).IsUnique();

        builder
            .HasMany(e => e.MemberAccounts)
            .WithMany(e => e.Conversations)
            .UsingEntity<AccountConversation>(BuildIntermediateModelConfig);
        builder
            .HasOne(e => e.OwnerAccount)
            .WithMany(e => e.OwnedConversations)
            .HasPrincipalKey(e => e.PublicId)
            .HasForeignKey(e => e.OwnerAccountId);
    }

    private static void BuildIntermediateModelConfig(EntityTypeBuilder<AccountConversation> builder)
    {
        builder.HasIndex(e => new { e.AccountResourceId, e.ConversationId });
        builder
            .HasOne(e => e.Account)
            .WithMany()
            .HasPrincipalKey(e => e.PublicId)
            .HasForeignKey(e => e.AccountResourceId);
        builder.HasOne(e => e.Conversation).WithMany().HasForeignKey(e => e.ConversationId);
    }
}
