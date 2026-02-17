using Mediator;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.DTOs;

public sealed record CreateConversationCommandDto(
    UserAccountId OwnerAccountId,
    ConversationOwnerId OwnerId,
    GroupName? GroupName,
    IEnumerable<GroupMemberId> MemberIds
) : ICommand<UseCaseResult<CreateConversationResponseDto>>;
