using MessageR.Server.Api.Bindings;

namespace MessageR.Server.Api.Models.BulkQueries;

public closed record BulkQueryParams : IBulkQueryParams
{
    public sealed record ByDelta(long AfterTime) : BulkQueryParams;

    public sealed record ByResourceIds(IEnumerable<string> ResourceIds) : BulkQueryParams;
}

public sealed record BulkQuery(string AccountId, BulkQueryParams Params)
    : BindableContract<BulkQuery>,
        IBulkQuery<BulkQueryParams>;
