using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Services.Abstractions.Dtos;

namespace MsgnR.Server.Services.Conversations.DTOs;

public sealed record ConversationsBulkQueryDto(
    UserAccountId AccountId,
    BulkQueryDtoContent<ConversationId> Content
) : BulkQueryDtoBase<ConversationId, ConversationQueryResponseDto>(AccountId, Content)
{
    public ConversationsBulkQueryDto()
        : this(default, BulkQueryDtoContent<ConversationId>.Default) { }
}
