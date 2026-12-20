using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Domain;
using MessageR.Server.Domain.Conversation.Specs;
using MessageR.Server.Domain.Messages;
using MessageR.Server.Domain.Messages.Specs;
using MessengeR.Server.Services.Abstractions.Handlers;
using MessengeR.Server.Services.Conversations.Mappers;
using MessengeR.Server.Services.Conversations.Messages.DTOs;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.Messages.UseCases;

public class BulkQueryMessagesHandler(IReadRepository<Message> readRepository)
    : BulkQueryHandlerBase<
        Message,
        MessageQuerySpec,
        MessageId,
        ConversationMessageReadModel,
        BulkQueryMessagesDto,
        MessagesQueryResponseDto
    >(readRepository);
