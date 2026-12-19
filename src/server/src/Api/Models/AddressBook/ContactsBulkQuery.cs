using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.AddressBook;

public sealed record ContactsBulkQueryParams(long AfterTime);

public sealed record ContactsBulkQuery(string ResourceId, ContactsBulkQueryParams Params)
    : BindableContract<ContactsBulkQuery>,
        IContractWithResourceId,
        IQueryContract<ContactsBulkQueryParams>;
