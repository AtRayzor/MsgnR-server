using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

public class
    RegisteredInstallationConfig : TableConfigBase<RegisteredInstallation, Guid>
{
    protected override void ConfigureModel(
        EntityTypeBuilder<RegisteredInstallation> builder
    )
    {
        builder
            .HasOne(e => e.Account)
            .WithMany(e => e.RegisteredInstallations)
            .HasForeignKey(e => e.AccountId);
    }
}