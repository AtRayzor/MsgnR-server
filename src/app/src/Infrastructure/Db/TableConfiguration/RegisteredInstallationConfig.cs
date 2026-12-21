using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MsgnR.Server.Core.PersistenceModels;

namespace MsgnR.Server.Infrastructure.Db.TableConfiguration;

public class RegisteredInstallationConfig : TableConfigBase<RegisteredInstallation, Guid>
{
    protected override void ConfigureModel(EntityTypeBuilder<RegisteredInstallation> builder)
    {
        builder
            .HasOne(e => e.Account)
            .WithMany(e => e.RegisteredInstallations)
            .HasForeignKey(e => e.AccountId);
    }
}
