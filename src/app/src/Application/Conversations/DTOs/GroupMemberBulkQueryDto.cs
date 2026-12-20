using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessengeR.Server.Services.Abstractions.Dtos;

namespace MessengeR.Server.Services.Conversations.DTOs;

public sealed record GroupMemberBulkQueryDto(
    UserAccountId AccountId,
    BulkQueryDtoContent<GroupMemberId> Content
) : BulkQueryDtoBase<GroupMemberId, GroupMemberQueryResponseDto>(AccountId, Content)
{
    public GroupMemberBulkQueryDto()
        : this(default, BulkQueryDtoContent<GroupMemberId>.Default) { }
};
