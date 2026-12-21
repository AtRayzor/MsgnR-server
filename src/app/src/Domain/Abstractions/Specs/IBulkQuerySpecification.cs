using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Domain.Abstractions.Specs;

public interface IBulkQuerySpecificationBase<TId, TPersistenceModel>
    where TPersistenceModel : IDataPersistenceModel<Guid>
{
    public static abstract IBulkQuerySpecificationBase<TId, TPersistenceModel> Create(
        UserAccountId accountId,
        DateTimeOffset afterTime
    );

    public static abstract IBulkQuerySpecificationBase<TId, TPersistenceModel> Create(
        IEnumerable<TId> ids
    );
}

public interface IBulkQuerySpecificationBase<TId, TPersistenceModel, TProjection>
    : IBulkQuerySpecificationBase<TId, TPersistenceModel>,
        IQuerySpecification<TPersistenceModel, TProjection>
    where TPersistenceModel : IDataPersistenceModel<Guid>
    where TProjection : notnull
{
    public static new abstract IBulkQuerySpecificationBase<
        TId,
        TPersistenceModel,
        TProjection
    > Create(UserAccountId accountId, DateTimeOffset afterTime);

    public static new abstract IBulkQuerySpecificationBase<
        TId,
        TPersistenceModel,
        TProjection
    > Create(IEnumerable<TId> ids);
}

public interface IBulkQuerySpecification<TId, TPersistenceModel, TSpec>
    : IBulkQuerySpecificationBase<TId, TPersistenceModel>
    where TId : struct, ITypeSafeId<Guid>
    where TPersistenceModel : IDataPersistenceModel<Guid>
    where TSpec : IBulkQuerySpecification<TId, TPersistenceModel, TSpec>
{
    public static new abstract TSpec Create(UserAccountId accountId, DateTimeOffset afterTime);

    public static new abstract TSpec Create(IEnumerable<TId> ids);

    static IBulkQuerySpecificationBase<TId, TPersistenceModel> IBulkQuerySpecificationBase<
        TId,
        TPersistenceModel
    >.Create(UserAccountId accountId, DateTimeOffset afterTime) =>
        TSpec.Create(accountId, afterTime);

    static IBulkQuerySpecificationBase<TId, TPersistenceModel> IBulkQuerySpecificationBase<
        TId,
        TPersistenceModel
    >.Create(IEnumerable<TId> ids) => TSpec.Create(ids);
}

public interface IBulkQuerySpecification<TId, TPersistenceModel, TProjection, TSpec>
    : IBulkQuerySpecificationBase<TId, TPersistenceModel, TProjection>,
        IBulkQuerySpecification<TId, TPersistenceModel, TSpec>
    where TId : struct, ITypeSafeId<Guid>
    where TPersistenceModel : IDataPersistenceModel<Guid>
    where TSpec : IBulkQuerySpecification<TId, TPersistenceModel, TProjection, TSpec>
    where TProjection : notnull
{
    static IBulkQuerySpecificationBase<
        TId,
        TPersistenceModel,
        TProjection
    > IBulkQuerySpecificationBase<TId, TPersistenceModel, TProjection>.Create(
        UserAccountId accountId,
        DateTimeOffset afterTime
    ) => TSpec.Create(accountId, afterTime);

    public static new abstract TSpec Create(UserAccountId accountId, DateTimeOffset afterTime);

    public static new abstract TSpec Create(IEnumerable<TId> ids);

    static IBulkQuerySpecificationBase<
        TId,
        TPersistenceModel,
        TProjection
    > IBulkQuerySpecificationBase<TId, TPersistenceModel, TProjection>.Create(
        IEnumerable<TId> ids
    ) => TSpec.Create(ids);
}
