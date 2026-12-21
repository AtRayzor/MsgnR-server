using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Services.Conversations.DTOs;

namespace MsgnR.Server.Services.Contacts.DTOs;

public sealed record ConversationBulkQueryDto(UserAccountId AccountId, DateTimeOffset AfterTime)
    : IUseCaseQuery<IEnumerable<ConversationQueryResponseDto>>
{
    public ConversationBulkQueryDto()
        : this(default, DateTimeOffset.FromUnixTimeMilliseconds(0)) { }
}
