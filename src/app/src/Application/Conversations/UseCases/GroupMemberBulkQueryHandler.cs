using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Conversation.Specs;
using MsgnR.Server.Services.Abstractions.Handlers;
using MsgnR.Server.Services.Conversations.DTOs;

namespace MsgnR.Server.Services.Conversations.UseCases;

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
