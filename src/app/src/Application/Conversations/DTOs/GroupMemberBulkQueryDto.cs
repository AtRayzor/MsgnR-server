using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Services.Abstractions.Dtos;

namespace MsgnR.Server.Services.Conversations.DTOs;

public sealed record GroupMemberBulkQueryDto(
    UserAccountId AccountId,
    BulkQueryDtoContent<GroupMemberId> Content
) : BulkQueryDtoBase<GroupMemberId, GroupMemberQueryResponseDto>(AccountId, Content)
{
    public GroupMemberBulkQueryDto()
        : this(default, BulkQueryDtoContent<GroupMemberId>.Default) { }
};
