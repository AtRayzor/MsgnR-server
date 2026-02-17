using System.Linq.Expressions;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;

namespace MessageR.Server.Domain;

public interface IQuerySpecification;

public interface IQuerySpecification<TPersistenceModel> : IQuerySpecification
    where TPersistenceModel : IDataPersistenceModel<Guid>
{
    Expression<Func<TPersistenceModel, bool>> Predicate { get; }
}

public interface IQuerySpecification<TPersistenceModel, TProjection>
    : IQuerySpecification<TPersistenceModel>
    where TPersistenceModel : IDataPersistenceModel<Guid>
    where TProjection : notnull
{
    Expression<Func<TPersistenceModel, TProjection>> Projection { get; }
}
