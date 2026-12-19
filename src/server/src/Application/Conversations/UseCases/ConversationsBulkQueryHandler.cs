using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Conversation.Specs;
using MessengeR.Server.Services.Abstractions.Handlers;
using MessengeR.Server.Services.Conversations.DTOs;

namespace MessengeR.Server.Services.Conversations.UseCases;

public class ConversationsBulkQueryHandler(IReadRepository<Conversation> readRepository)
    : BulkQueryHandlerBase<
        Conversation,
        ConversationDetailsQuerySpec,
        ConversationId,
        ConversationDetailReadModel,
        ConversationsBulkQueryDto,
        ConversationQueryResponseDto
    >(readRepository);
