using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessengeR.Server.Services.Abstractions.Dtos;

namespace MessengeR.Server.Services.Conversations.DTOs;

public sealed record ConversationsBulkQueryDto(
    UserAccountId AccountId,
    BulkQueryDtoContent<ConversationId> Content
) : BulkQueryDtoBase<ConversationId, ConversationQueryResponseDto>(AccountId, Content)
{
    public ConversationsBulkQueryDto()
        : this(default, BulkQueryDtoContent<ConversationId>.Default) { }
}
