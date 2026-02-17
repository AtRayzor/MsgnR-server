using Mediator;
using MessageR.Server.Domain.UserConversations;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.DTOs;

public readonly record struct UserConversationsQueryDto(UserConversationAccountId AccountId)
    : IQuery<UseCaseResult<IEnumerable<UserConversationReadModel>>>;
