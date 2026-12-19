using Mediator;
using MessageR.Server.Core;
using MessageR.Server.Domain.Accounts;

namespace MessengeR.Server.Services.Abstractions.Dtos;

public abstract record BulkQueryDtoBase<TId>(
    UserAccountId AccountId,
    BulkQueryDtoContent<TId> Content
)
    where TId : struct, ITypeSafeId<Guid>;

public closed record BulkQueryDtoContent<TId>
    where TId : ITypeSafeId<Guid>
{
    public sealed record ByDelta(DateTimeOffset AfterTime) : BulkQueryDtoContent<TId>;

    public sealed record ByResourceIds(IEnumerable<TId> ResourceIds) : BulkQueryDtoContent<TId>;

    internal static BulkQueryDtoContent<TId> Default =>
        field ??= new ByDelta(DateTimeOffset.MinValue);
}

public closed record BulkQueryDtoBase<TId, TResponse>(
    UserAccountId AccountId,
    BulkQueryDtoContent<TId> Content
) : BulkQueryDtoBase<TId>(AccountId, Content), IUseCaseQuery<IEnumerable<TResponse>>
    where TId : struct, ITypeSafeId<Guid>
{
    public BulkQueryDtoBase()
        : this(default, BulkQueryDtoContent<TId>.Default) { }
}
