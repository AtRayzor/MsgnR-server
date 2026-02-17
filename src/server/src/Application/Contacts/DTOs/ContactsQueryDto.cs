using Mediator;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Contacts.DTOs;

public record ContactsQueryDto : IRequest<UseCaseResult<IEnumerable<ContactsQueryResponseDto>>>;
