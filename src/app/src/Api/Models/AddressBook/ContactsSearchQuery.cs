using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;
using MessageR.Server.Domain.AddressBook;

namespace MessageR.Server.Api.Models.AddressBook;

public sealed record ContactsSearchQueryParams(string? Q, IEnumerable<SearchType> SearchTypes);

public sealed record ContactsSearchQuery(string AccountId, ContactsSearchQueryParams Params)
    : BindableContract<ContactsSearchQuery>,
        IContractWithAccountId,
        IQueryContract<ContactsSearchQueryParams>;
