using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Conversation.Specs;
using MessengeR.Server.Services.Abstractions.Handlers;
using MessengeR.Server.Services.Conversations.DTOs;

namespace MessengeR.Server.Services.Conversations.UseCases;

internal sealed class GroupMemberBulkQueryHandler(
    IReadRepository<AccountConversation> readRepository
)
    : BulkQueryHandlerBase<
        AccountConversation,
        GroupMemberQuerySpec,
        GroupMemberId,
        GroupMemberReadModel,
        GroupMemberBulkQueryDto,
        GroupMemberQueryResponseDto
    >(readRepository);
