using MsgnR.Server.Core.PersistenceModels;

namespace MsgnR.Server.Domain.Abstractions.Specs;

public interface ISyncQuerySpecification<TPersistenceModel, TProjection>
    : IQuerySpecification<TPersistenceModel, TProjection>
    where TPersistenceModel : ISyncablePersistenceModel<Guid>
    where TProjection : notnull;
