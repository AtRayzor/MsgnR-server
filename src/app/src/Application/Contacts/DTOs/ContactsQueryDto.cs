using Mediator;
using MessageR.Server.Domain.Accounts;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.DTOs;

public record ContactsQueryDto(UserAccountId AccountId)
    : IRequest<UseCaseResult<IEnumerable<ContactQueryResponseDto>>>;
