using Mediator;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Contacts.DTOs;

public record ContactsQueryDto(UserAccountId AccountId)
    : IRequest<UseCaseResult<IEnumerable<ContactQueryResponseDto>>>;
