using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.AddressBook;

public sealed record ContactQueryParams(string AddressBookId, string ContactId);

public sealed record ContactQuery(ContactQueryParams Params)
    : BindableContract<ContactQuery>,
        IQueryContract<ContactQueryParams>;
