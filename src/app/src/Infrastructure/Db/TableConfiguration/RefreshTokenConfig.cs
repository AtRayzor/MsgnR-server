using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MsgnR.Server.Core.PersistenceModels;

namespace MsgnR.Server.Infrastructure.Db.TableConfiguration;

public class RefreshTokenConfig : IEntityTypeConfiguration<RefreshToken>
{
    public void Configure(EntityTypeBuilder<RefreshToken> builder)
    {
        builder.HasKey(e => e.Id);
        builder.Property(e => e.Token).HasMaxLength(4096);
        builder
            .HasOne(e => e.Account)
            .WithMany(e => e.RefreshTokens)
            .HasForeignKey(e => e.AccountId);
    }
}
