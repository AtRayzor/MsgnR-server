using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Conversation.Specs;
using MsgnR.Server.Services.Abstractions.Handlers;
using MsgnR.Server.Services.Conversations.DTOs;

namespace MsgnR.Server.Services.Conversations.UseCases;

public class ConversationsBulkQueryHandler(IReadRepository<Conversation> readRepository)
    : BulkQueryHandlerBase<
        Conversation,
        ConversationDetailsQuerySpec,
        ConversationId,
        ConversationDetailReadModel,
        ConversationsBulkQueryDto,
        ConversationQueryResponseDto
    >(readRepository);
