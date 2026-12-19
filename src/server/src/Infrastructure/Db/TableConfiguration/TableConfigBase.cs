using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using Npgsql.Schema;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

public abstract class TableConfigBase<TEntity, TId> : IEntityTypeConfiguration<TEntity>
    where TEntity : class, IDataPersistenceModel<TId>
    where TId : notnull
{
    public void Configure(EntityTypeBuilder<TEntity> builder)
    {
        builder.HasKey(e => e.Id);
        builder.HasKey(e => e.Id);
        builder
            .Property(e => e.CreatedAt)
            .HasDefaultValueSql("CURRENT_TIMESTAMP")
            .HasTimeStampWithoutTimeZoneColumType()
            .ValueGeneratedOnAdd()
            .HasSentinel(default);
        builder
            .Property(e => e.UpdatedAt)
            .HasDefaultValueSql("CURRENT_TIMESTAMP")
            .HasTimeStampWithoutTimeZoneColumType()
            .ValueGeneratedOnUpdate();

        builder.Property(e => e.DeletedAt).HasTimeStampWithoutTimeZoneColumType();

        PreConfigureModel(builder);
        ConfigureModel(builder);
    }

    protected virtual void PreConfigureModel(EntityTypeBuilder<TEntity> builder) { }

    protected abstract void ConfigureModel(EntityTypeBuilder<TEntity> builder);
}

public abstract class IdempotentTableConfigBase<TEntity, TId> : TableConfigBase<TEntity, TId>
    where TEntity : class, IIdempotentPersistenceModel<TId>
    where TId : notnull
{
    protected sealed override void PreConfigureModel(EntityTypeBuilder<TEntity> builder)
    {
        builder.HasIndex(e => e.IdempotencyId).IsUnique();
    }
}
