using System.Collections.ObjectModel;
using System.Data.Common;
using System.Globalization;
using System.Linq.Expressions;
using System.Reflection;
using Fyxr.Server.Infrastructure.Extensions.Upsert;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Infrastructure;
using Microsoft.EntityFrameworkCore.Metadata;
using ZLinq;
using ZLinq.Linq;

namespace MessageR.Server.Infrastructure.Extensions.Upsert;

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
        )
        {
            if (entities.ToArray() is not { Length: > 0 } entitiesArray)
            {
                return;
            }

            BulkAddOrUpdateCore(dbSet, entitiesArray, optionsAction);
        }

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
        )
        {
            if (entities.ToArray() is not { Length: > 0 } entitiesArray)
            {
                return Task.CompletedTask;
            }

            return BulkAddOrUpdateCoreAsync(dbSet, entitiesArray, optionsAction);
        }
    }

    private static void BulkAddOrUpdateCore<TEntity>(
        DbSet<TEntity> dbSet,
        IEnumerable<TEntity> entities,
        Expression<Action<AddOrUpdateOptions<TEntity>>>? optionsAction = null
    )
        where TEntity : class
    {
        var dbContext = dbSet.GetService<ICurrentDbContext>().Context;
        using var dbConnection = dbContext.Database.GetDbConnection();
        using var command = dbConnection.CreateCommand();
        var sqlTemplate = Core(dbSet, entities, optionsAction, command, out var insertValues);

        dbContext.Database.BeginTransaction();
        dbContext.Database.ExecuteSqlRaw(sqlTemplate, insertValues.SelectMany(r => r));
        dbContext.Database.ExecuteSqlRaw(sqlTemplate, insertValues.Select(EF.Parameter));
    }

    private static async Task BulkAddOrUpdateCoreAsync<TEntity>(
        DbSet<TEntity> dbSet,
        IEnumerable<TEntity> entities,
        Expression<Action<AddOrUpdateOptions<TEntity>>>? optionsAction = null
    )
        where TEntity : class
    {
        var dbContext = dbSet.GetService<ICurrentDbContext>().Context;
        var dbConnection = dbContext.Database.GetDbConnection();
        await using var command = dbConnection.CreateCommand();

        var sqlTemplate = Core(dbSet, entities, optionsAction, command, out var insertValues);

        await using var transaction = await dbContext
            .Database.BeginTransactionAsync()
            .ConfigureAwait(ConfigureAwaitOptions.None);
        await dbContext
            .Database.ExecuteSqlRawAsync(
                sqlTemplate,
                [.. insertValues.SelectMany(r => r.Select(object (p) => p.Parameter))]
            )
            .ConfigureAwait(ConfigureAwaitOptions.None);
        await transaction.CommitAsync().ConfigureAwait(ConfigureAwaitOptions.None);
    }

    private static string Core<TEntity>(
        DbSet<TEntity> dbSet,
        IEnumerable<TEntity> entities,
        Expression<Action<AddOrUpdateOptions<TEntity>>>? optionsAction,
        DbCommand command,
        out ParameterDefinition[][] parameterDefinitions
    )
        where TEntity : class
    {
        var entityType = typeof(TEntity);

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
        var resolvedProps = ResolveProps(
            entityInfo.PropertyColumnMap.Keys.ToArray(),
            visitor.MethodToPropertiesMap
        );

        var dbInsertProps = resolvedProps
            .InsertProps.Union(resolvedProps.UpdateProps)
            .LeftJoin(entityInfo.Properties, p => p, prop => prop.Name, (_, prop) => prop)
            .OfType<IProperty>()
            .ToArray();

        var entityProperties = entityType.GetProperties().ToDictionary(p => p.Name).AsReadOnly();
        var paramFactoryBuilder = CreateDbParamFactoryBuilder<TEntity>(
            command,
            dbInsertProps.Length,
            entityProperties
        );
        var parameterFactories = dbInsertProps
            .OrderBy(p => p.Name, StringComparer.Ordinal)
            .Select(paramFactoryBuilder)
            .ToArray();

        TEntity[] tEntities = [.. entities];
        parameterDefinitions =
        [
            .. tEntities.Select(
                (e, rowIdx) => parameterFactories.Select(factory => factory(e, rowIdx)).ToArray()
            ),
        ];

        return SqlFactory.RenderSqlTemplate(
            tEntities.Length,
            ref resolvedProps,
            entityInfo,
            parameterDefinitions,
            visitor.BinaryExpressionMap
        );
    }

    private static Func<
        IProperty,
        int,
        Func<TEntity, int, ParameterDefinition>
    > CreateDbParamFactoryBuilder<TEntity>(
        DbCommand command,
        int columnCount,
        ReadOnlyDictionary<string, PropertyInfo> entityProperties
    )
        where TEntity : class
    {
        return (prop, idx) =>
            CreateDbParamFactoryCore<TEntity>(prop, command, idx, columnCount, entityProperties);
    }

    private static Func<TEntity, int, ParameterDefinition> CreateDbParamFactoryCore<TEntity>(
        IProperty property,
        DbCommand command,
        int index,
        int columnCount,
        ReadOnlyDictionary<string, PropertyInfo> entityProperties
    )
        where TEntity : class
    {
        var typeMapping = property.GetRelationalTypeMapping();

        return Factory;

        ParameterDefinition Factory(TEntity entity, int rowIndex)
        {
            if (entityProperties.GetValueOrDefault(property.Name) is not { } propertyInfo)
            {
                throw new InvalidOperationException(
                    $"The factory for the parameter with name {property.Name} could not be constructed."
                );
            }

            var paramIndex = rowIndex * columnCount + index;
            var paramName = $"@p{paramIndex}";
            var value = propertyInfo.GetValue(entity);
            var dbParam = typeMapping.CreateParameter(command, paramName, value);

            return new ParameterDefinition(property.Name, dbParam);
        }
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

internal record struct ParameterDefinition(string PropertyName, DbParameter Parameter);
