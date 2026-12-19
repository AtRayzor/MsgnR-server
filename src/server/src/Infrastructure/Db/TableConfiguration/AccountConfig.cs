using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using Npgsql.EntityFrameworkCore.PostgreSQL.ValueGeneration;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

internal class AccountConfig : TableConfigBase<Account, Guid>
{
    protected override void ConfigureModel(EntityTypeBuilder<Account> builder)
    {
        builder.HasIndex(e => e.PublicId);
        builder
            .Property(e => e.AddressBookId)
            .ValueGeneratedOnAdd()
            .HasValueGenerator<NpgsqlSequentialGuidValueGenerator>();
        builder.Property(e => e.GivenName).HasMaxLength(50);
        builder.Property(e => e.FamilyName).HasMaxLength(50);
        builder.Property(e => e.PhoneNumber).HasMaxLength(16);
        builder.Property(e => e.Preferrences).HasColumnType("jsonb");
        builder.Property(e => e.ResourceCreatedAt).HasDefaultValueSql("CURRENT_TIMESTAMP");
        builder.Property(e => e.FallbackColor).HasMaxLength(9);

        builder
            .Property(e => e.AccountNumber)
            .HasColumnType("BIGINT")
            .HasDefaultValueSql("nextval('\"AccountNumbers\"')")
            .ValueGeneratedOnAdd();
        builder.HasOne(e => e.User).WithOne(e => e.Account).HasForeignKey<Account>(e => e.UserId);
    }
}
