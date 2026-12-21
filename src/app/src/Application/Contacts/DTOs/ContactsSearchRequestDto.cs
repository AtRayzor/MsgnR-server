using Mediator;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.AddressBook;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Contacts.DTOs;

public sealed record ContactsSearchRequestDto(
    UserAccountId UserAccountId,
    SearchText SearchText,
    IEnumerable<SearchType> SearchType
) : IRequest<UseCaseResult<IEnumerable<ContactQueryResponseDto>>>;
