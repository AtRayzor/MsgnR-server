using System.Linq.Expressions;
using System.Reflection;
using MessageR.Server.Core.Utils;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Infrastructure;
using Microsoft.EntityFrameworkCore.Metadata;
using Npgsql;
using ZLinq;
using ZLinq.Linq;

namespace Fyxr.Server.Infrastructure.Extensions.Upsert;

internal static class UpsertCommand
{
    extension<TEntity>(DbSet<TEntity> dbSet)
        where TEntity : class
    {
        public void AddOrUpdate(
            TEntity entity,
            Expression<Action<AddOrUpdateOptions<TEntity>>> optionsAction
        ) => BulkAddOrUpdateCore(dbSet, [entity], optionsAction);

        public void AddOrUpdate(TEntity entity) => BulkAddOrUpdateCore(dbSet, [entity]);

        public void BulkAddOrUpdate(IEnumerable<TEntity> entities) =>
            BulkAddOrUpdateCore(dbSet, entities);

        public void BulkAddOrUpdate(
            IEnumerable<TEntity> entities,
            Expression<Action<AddOrUpdateOptions<TEntity>>> optionsAction
        ) => BulkAddOrUpdateCore(dbSet, entities, optionsAction);

        public Task AddOrUpdateAsync(TEntity entity) => BulkAddOrUpdateCoreAsync(dbSet, [entity]);

        public Task AddOrUpdateAsync(
            TEntity entity,
            Expression<Action<AddOrUpdateOptions<TEntity>>> optionsAction
        ) => BulkAddOrUpdateCoreAsync(dbSet, [entity], optionsAction);

        public Task BulkAddOrUpdateAsync(IEnumerable<TEntity> entities) =>
            BulkAddOrUpdateCoreAsync(dbSet, entities);

        public Task BulkAddOrUpdateAsync(
            IEnumerable<TEntity> entities,
            Expression<Action<AddOrUpdateOptions<TEntity>>> optionsAction
        ) => BulkAddOrUpdateCoreAsync(dbSet, entities, optionsAction);
    }

    private static void BulkAddOrUpdateCore<TEntity>(
        DbSet<TEntity> dbSet,
        IEnumerable<TEntity> entities,
        Expression<Action<AddOrUpdateOptions<TEntity>>>? optionsAction = null
    )
        where TEntity : class
    {
        var sqlTemplate = Core(
            dbSet,
            entities,
            optionsAction,
            out var dbContext,
            out var insertValues
        );

        dbContext.Database.BeginTransaction();
        dbContext.Database.ExecuteSqlRaw(sqlTemplate, insertValues.Select(EF.Parameter));
    }

    private static async Task BulkAddOrUpdateCoreAsync<TEntity>(
        DbSet<TEntity> dbSet,
        IEnumerable<TEntity> entities,
        Expression<Action<AddOrUpdateOptions<TEntity>>>? optionsAction = null
    )
        where TEntity : class
    {
        var sqlTemplate = Core(
            dbSet,
            entities,
            optionsAction,
            out var dbContext,
            out var insertValues
        );

        await using var transaction = await dbContext.Database.BeginTransactionAsync();
        await dbContext.Database.ExecuteSqlRawAsync(
            sqlTemplate,
            TransformInsertValues(insertValues)
        );
        await transaction.CommitAsync();
    }

    private static object[] TransformInsertValues(object[] values)
    {
        return TransformEnumerable(values).ToArray();

        static IEnumerable<object> TransformEnumerable(object[] values)
        {
            foreach (var valueObj in values)
            {
                switch (valueObj)
                {
                    case NpgsqlParameter<DateTime>
                    {
                        ParameterName: var name,
                        TypedValue: var dateTime
                    }:
                    {
                        yield return new NpgsqlParameter<DateTime>(
                            name,
                            dateTime.ToUniversalTime().ToUnspecified()
                        );
                        continue;
                    }
                    case NpgsqlParameter<DateTimeOffset>
                    {
                        ParameterName: var name,
                        TypedValue: { Offset: var offset } dateTimeOffset
                    } when offset != TimeSpan.Zero:
                    {
                        yield return new NpgsqlParameter<DateTimeOffset>(
                            name,
                            dateTimeOffset.ToUniversalTime()
                        );
                        continue;
                    }
                    default:
                    {
                        yield return valueObj;
                        continue;
                    }
                }
            }
        }
    }

    private static string Core<TEntity>(
        DbSet<TEntity> dbSet,
        IEnumerable<TEntity> entities,
        Expression<Action<AddOrUpdateOptions<TEntity>>>? optionsAction,
        out DbContext dbContext,
        out object[] insertValues
    )
        where TEntity : class
    {
        var entityType = typeof(TEntity);
        dbContext = dbSet.GetService<ICurrentDbContext>().Context;

        if (optionsAction is null && entityType.GetProperty("Id") is null)
        {
            throw new ArgumentException(
                "Either optionsAction must be provided or entity must " + "have an Id property",
                nameof(optionsAction)
            );
        }

        var visitor = new ConfigurationExpressionVisitor<TEntity>();
        visitor.Visit(optionsAction);
        var entityInfo = GetEntityInfo(dbSet.EntityType);
        var properties = entityType.GetProperties();
        var resolvedProps = ResolveProps(
            entityInfo.PropertyColumnMap.Keys.ToArray(),
            visitor.MethodToPropertiesMap
        );
        var columnPropsInfo = properties
            .AsValueEnumerable()
            .IntersectBy(
                entityInfo
                    .Properties.AsValueEnumerable()
                    .Select(prop => prop.Name)
                    .Intersect(resolvedProps.ColumnProps),
                prop => prop.Name
            )
            .ToArray();
        TEntity[] tEntities = [.. entities];
        insertValues = DbFormatter.GetInsertValues(
            tEntities,
            columnPropsInfo,
            resolvedProps.ColumnProps
        );

        return SqlFactory.RenderSqlTemplate(
            tEntities.Length,
            ref resolvedProps,
            ref entityInfo,
            visitor.BinaryExpressionMap
        );
    }

    private static ResolvedProps ResolveProps(
        string[] propertyNames,
        Dictionary<string, List<PropertyInfo>> methodPropertyMap
    )
    {
        var matchOnProps = methodPropertyMap.TryGetValue(
            nameof(AddOrUpdateOptions<>.MatchOn),
            out var mpl
        )
            ? mpl.AsValueEnumerable()
                .IntersectBy(propertyNames, prop => prop.Name)
                .Select(prop => prop.Name)
                .Order()
                .ToArray()
            : ["Id"];
        var excludeFromInsertProps = methodPropertyMap.TryGetValue(
            nameof(AddOrUpdateOptions<>.ExcludeFromAdd),
            out var efa
        )
            ? efa.AsValueEnumerable().Select(prop => prop.Name)
            : new ValueEnumerable<ListSelect<PropertyInfo, string>, string>(
                new ListSelect<PropertyInfo, string>([], _ => string.Empty)
            );
        var excludeFromUpdateProps = methodPropertyMap.TryGetValue(
            nameof(AddOrUpdateOptions<>.ExcludeFromUpdate),
            out var efu
        )
            ? efu.AsValueEnumerable().Select(prop => prop.Name)
            : new ValueEnumerable<ListSelect<PropertyInfo, string>, string>(
                new ListSelect<PropertyInfo, string>([], _ => string.Empty)
            );
        var insertProps = propertyNames
            .AsValueEnumerable()
            .Except(excludeFromInsertProps)
            .Order()
            .ToArray();
        var updateProps = propertyNames
            .AsValueEnumerable()
            .Except(excludeFromUpdateProps)
            .Order()
            .ToArray();
        var columnProps = insertProps.AsValueEnumerable().Union(updateProps).Order().ToArray();

        return new ResolvedProps
        {
            ColumnProps = columnProps,
            MatchOnProps = matchOnProps,
            InsertProps = insertProps,
            UpdateProps = updateProps,
        };
    }

    private static EntityInfo GetEntityInfo(IEntityType entityType)
    {
        var properties = entityType.GetProperties().ToArray();
        var propertyColumnMap = properties.ToDictionary(
            prop => prop.Name,
            prop => prop.GetColumnName()
        );

        return new EntityInfo
        {
            TableName = entityType.GetTableName(),
            Schema = entityType.GetSchema(),
            Properties = properties,
            PropertyColumnMap = propertyColumnMap,
        };
    }
}
