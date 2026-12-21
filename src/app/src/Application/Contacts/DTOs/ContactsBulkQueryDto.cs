using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Services.Contacts.DTOs;

public sealed record ContactsBulkQueryDto(
    AccountResourceId AccountResourceId,
    DateTimeOffset AfterTime
) : IUseCaseQuery<IEnumerable<ContactQueryResponseDto>>;
