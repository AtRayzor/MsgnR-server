using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

public class AccountRelationshipConfig : TableConfigBase<AccountRelationship, Guid>
{
    protected override void ConfigureModel(EntityTypeBuilder<AccountRelationship> builder)
    {
        builder.Property(e => e.ResourceCreatedAt).HasDefaultValueSql("CURRENT_TIMESTAMP");
        builder
            .HasIndex(e => new
            {
                e.AddressBookId,
                e.AccountId,
                e.TargetAccountId,
                e.Kind,
            })
            .IsUnique();

        builder
            .HasOne(e => e.Account)
            .WithMany(e => e.AccountRelationships)
            .HasForeignKey(e => e.AccountId);
        builder.HasOne(e => e.TargetAccount).WithMany().HasForeignKey(e => e.TargetAccountId);
    }
}
