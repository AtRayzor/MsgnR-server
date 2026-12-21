namespace MsgnR.Server.Api.Models.AddressBook;

public sealed record MatchContactsQueryParams(string? Number, string? Email, string? DisplayName);

public sealed record MatchContactsQuery(IEnumerable<MatchContactsQueryParams> Params);
