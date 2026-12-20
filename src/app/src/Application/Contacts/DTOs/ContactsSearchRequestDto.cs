using Mediator;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.DTOs;

public sealed record ContactsSearchRequestDto(
    UserAccountId UserAccountId,
    SearchText SearchText,
    IEnumerable<SearchType> SearchType
) : IRequest<UseCaseResult<IEnumerable<ContactQueryResponseDto>>>;
