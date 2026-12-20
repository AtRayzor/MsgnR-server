using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using static MessageR.Server.Core.Rules.MaxStringResourceLengths;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

internal static class ColumnConfigExtensions
{
    extension<TPersistenceModel>(EntityTypeBuilder<TPersistenceModel> builder)
        where TPersistenceModel : class, IMaybeClientCreatedResourcePersistenceModel<Guid>
    {
        public PropertyBuilder<string?> ConfigureClientId() =>
            builder.Property(e => e.ClientId).HasMaxLength(MaxClientIdLength);
    }
}
