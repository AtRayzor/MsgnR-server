using MsgnR.Server.Api.Models.BulkQueries;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Abstractions.Dtos;

namespace MsgnR.Server.Api.Mappers.BulkQueries;

public static class BulkQueryMappers
{
    extension<TId, TDto>(BulkQuery bulkQuery)
        where TDto : BulkQueryDtoBase<TId>, new()
        where TId : struct, ITypeSafeId<Guid>
    {
        public TDto ToDto() =>
            new()
            {
                AccountId = UserAccountId.FromBase64(bulkQuery.AccountId),
                Content = MapPayload<TId>(bulkQuery.Params),
            };
    }

    private static BulkQueryDtoContent<TId> MapPayload<TId>(BulkQueryParams @params)
        where TId : struct, ITypeSafeId<Guid> =>
        @params switch
        {
            BulkQueryParams.ByDelta(var afterTime) => new BulkQueryDtoContent<TId>.ByDelta(
                DateTimeOffset.FromUnixTimeMilliseconds(afterTime)
            ),
            BulkQueryParams.ByResourceIds(var resourceIds) =>
                new BulkQueryDtoContent<TId>.ByResourceIds(
                    resourceIds.Select(Base64Encoding.ConvertFromBase64Id<TId>)
                ),
        };
}
