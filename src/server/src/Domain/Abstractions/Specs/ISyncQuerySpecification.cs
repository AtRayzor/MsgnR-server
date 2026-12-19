using MessageR.Server.Core.PersistenceModels;

namespace MessageR.Server.Domain;

public interface ISyncQuerySpecification<TPersistenceModel, TProjection>
    : IQuerySpecification<TPersistenceModel, TProjection>
    where TPersistenceModel : ISyncablePersistenceModel<Guid>
    where TProjection : notnull;
