using MessageR.Server.Core.PersistenceModels;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace MessageR.Server.Infrastructure.Db.TableConfiguration;

internal abstract class TableConfigBase<TEntity, TId> : IEntityTypeConfiguration<TEntity> where TEntity : class, IDataPersistenceModel<TId> where TId : notnull {
    public void Configure(EntityTypeBuilder<TEntity> builder)
    {
        builder.HasKey(e => e.Id);
        builder.Property(e => e.CreatedAt).HasDefaultValueSql();
        
        builder.HasKey(e => e.Id);
        builder
            .Property(e => e.CreatedAt)
            .HasDefaultValueSql("CURRENT_TIMESTAMP")
            .ValueGeneratedOnAdd();
        builder
            .Property(e => e.UpdatedAt)
            .HasDefaultValueSql("CURRENT_TIMESTAMP")
            .ValueGeneratedOnUpdate();
        
        ConfigureModel(builder);
    }

    protected abstract void ConfigureModel(EntityTypeBuilder<TEntity> builder);
}