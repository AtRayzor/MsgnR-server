using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain.Abstractions.Specs;

namespace MsgnR.Server.Infrastructure.Specifications;

internal static class QuerySpecTranslators
{
    extension<TModel, TReadModel>(IQueryable<TModel> queryable)
        where TModel : class, IDataPersistenceModel<Guid>
        where TReadModel : notnull
    {
        public IQueryable<TReadModel> ApplySpec(IQuerySpecification<TModel, TReadModel> spec) =>
            ApplySpecCore(spec, queryable);

        public IQueryable<TReadModel> ApplySpec(
            IQuerySpecification<TModel, IEnumerable<TReadModel>> spec
        ) => ApplySpecCore(spec, queryable);
    }

    private static IQueryable<TReadModel> ApplySpecCore<TModel, TReadModel>(
        IQuerySpecification<TModel, IEnumerable<TReadModel>> spec,
        IQueryable<TModel> queryable
    )
        where TModel : class, IDataPersistenceModel<Guid>
        where TReadModel : notnull =>
        TranslateQueryCore(spec, queryable).SelectMany(spec.Projection);

    private static IQueryable<TReadModel> ApplySpecCore<TModel, TReadModel>(
        IQuerySpecification<TModel, TReadModel> spec,
        IQueryable<TModel> queryable
    )
        where TModel : class, IDataPersistenceModel<Guid>
        where TReadModel : notnull => TranslateQueryCore(spec, queryable).Select(spec.Projection);

    private static IQueryable<TModel> TranslateQueryCore<TModel>(
        IQuerySpecification<TModel> spec,
        IQueryable<TModel> queryable
    )
        where TModel : class, IDataPersistenceModel<Guid>
    {
        var query = queryable.Where(spec.Predicate);

        if (spec is IOrderable<TModel> { OrderBy: { } orderBy, Direction: var direction })
        {
            query =
                direction is OrderDirection.Ascending
                    ? query.OrderBy(orderBy)
                    : query.OrderByDescending(orderBy);
        }

        if (spec is IPaginated<TModel> { Skip: >= 0 and var skip, Take: > 0 and var take })
        {
            query = query.Skip(skip).Take(take);
        }

        return query;
    }
}
