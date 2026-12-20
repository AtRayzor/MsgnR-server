using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.AddressBook;

public sealed record ContactQueryParams(string AddressBookId, string ContactId);

public sealed record ContactQuery(ContactQueryParams Params)
    : BindableContract<ContactQuery>,
        IQueryContract<ContactQueryParams>;
