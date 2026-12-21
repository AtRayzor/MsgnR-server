using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Messages;
using MsgnR.Server.Services.Abstractions.Dtos;

namespace MsgnR.Server.Services.Conversations.Messages.DTOs;

public sealed record BulkQueryMessagesDto(
    UserAccountId AccountId,
    BulkQueryDtoContent<MessageId> Content
) : BulkQueryDtoBase<MessageId, MessagesQueryResponseDto>(AccountId, Content)
{
    public BulkQueryMessagesDto()
        : this(default, BulkQueryDtoContent<MessageId>.Default) { }
}
