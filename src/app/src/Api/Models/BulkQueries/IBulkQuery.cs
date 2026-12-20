using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.BulkQueries;

public interface IBulkQueryParams;

public interface IBulkQuery<out TParams> : IContractWithParams<TParams>, IContractWithAccountId
    where TParams : IBulkQueryParams;
