using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessengeR.Server.Services.Conversations.DTOs;

namespace MessengeR.Server.Services.Contacts.DTOs;

public sealed record ConversationBulkQueryDto(UserAccountId AccountId, DateTimeOffset AfterTime)
    : IUseCaseQuery<IEnumerable<ConversationQueryResponseDto>>
{
    public ConversationBulkQueryDto()
        : this(default, DateTimeOffset.FromUnixTimeMilliseconds(0)) { }
}
