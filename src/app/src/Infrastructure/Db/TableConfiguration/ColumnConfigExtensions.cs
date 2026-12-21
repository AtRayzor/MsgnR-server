using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MsgnR.Server.Core.PersistenceModels;
using static MsgnR.Server.Core.Rules.MaxStringResourceLengths;

namespace MsgnR.Server.Infrastructure.Db.TableConfiguration;

internal static class ColumnConfigExtensions
{
    extension<TPersistenceModel>(EntityTypeBuilder<TPersistenceModel> builder)
        where TPersistenceModel : class, IMaybeClientCreatedResourcePersistenceModel<Guid>
    {
        public PropertyBuilder<string?> ConfigureClientId() =>
            builder.Property(e => e.ClientId).HasMaxLength(MaxClientIdLength);
    }
}
