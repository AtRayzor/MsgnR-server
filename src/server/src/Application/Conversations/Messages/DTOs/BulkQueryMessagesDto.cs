using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Abstractions.Dtos;
using MessengeR.Server.Services.Conversations.DTOs;

namespace MessengeR.Server.Services.Conversations.Messages.DTOs;

public sealed record BulkQueryMessagesDto(
    UserAccountId AccountId,
    BulkQueryDtoContent<MessageId> Content
) : BulkQueryDtoBase<MessageId, MessagesQueryResponseDto>(AccountId, Content)
{
    public BulkQueryMessagesDto()
        : this(default, BulkQueryDtoContent<MessageId>.Default) { }
}
