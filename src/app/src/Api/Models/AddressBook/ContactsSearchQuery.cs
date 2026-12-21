using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;
using MsgnR.Server.Domain.AddressBook;

namespace MsgnR.Server.Api.Models.AddressBook;

public sealed record ContactsSearchQueryParams(string? Q, IEnumerable<SearchType> SearchTypes);

public sealed record ContactsSearchQuery(string AccountId, ContactsSearchQueryParams Params)
    : BindableContract<ContactsSearchQuery>,
        IContractWithAccountId,
        IQueryContract<ContactsSearchQueryParams>;
