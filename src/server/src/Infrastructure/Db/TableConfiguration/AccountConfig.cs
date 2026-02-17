using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

internal class AccountConfig : TableConfigBase<Account, Guid>
{
    protected override void ConfigureModel(EntityTypeBuilder<Account> builder)
    {
        builder.HasIndex(e => e.PublicId);
        builder.Property(e => e.GivenName).HasMaxLength(50);
        builder.Property(e => e.FamilyName).HasMaxLength(50);
        builder.Property(e => e.PhoneAreaCode).HasMaxLength(5);
        builder.Property(e => e.PhoneAreaCode).HasMaxLength(5);
        builder.Property(e => e.SubscriberNumber).HasMaxLength(10);

        builder
            .Property(e => e.AccountNumber)
            .HasColumnType("BIGINT")
            .HasDefaultValueSql("nextval('\"AccountNumbers\"')")
            .ValueGeneratedOnAdd();
        builder.HasOne(e => e.User).WithOne(e => e.Account).HasForeignKey<Account>(e => e.UserId);
    }
}
