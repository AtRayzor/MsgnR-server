using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.AddressBook;

public sealed record ContactsBulkQueryParams(long AfterTime);

public sealed record ContactsBulkQuery(string ResourceId, ContactsBulkQueryParams Params)
    : BindableContract<ContactsBulkQuery>,
        IContractWithResourceId,
        IQueryContract<ContactsBulkQueryParams>;
