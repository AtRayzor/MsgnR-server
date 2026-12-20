using MessageR.Server.Domain.Accounts;

namespace MessengeR.Server.Services.Contacts.DTOs;

public sealed record ContactsBulkQueryDto(
    AccountResourceId AccountResourceId,
    DateTimeOffset AfterTime
) : IUseCaseQuery<IEnumerable<ContactQueryResponseDto>>;
