using Mediator;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Services.Result;

namespace MsgnR.Server.Services.Conversations.DTOs;

public sealed record CreateConversationCommandDto(
    AccountResourceId OwnerResourceId,
    ConversationId ConversationId,
    GroupId GroupId,
    ConversationOwnerId OwnerId,
    DateTimeOffset ResourceCreatedAt,
    GroupName? GroupName,
    IEnumerable<GroupMemberId> MemberIds
) : ICommand<UseCaseResult<CreateConversationResponseDto>>;
