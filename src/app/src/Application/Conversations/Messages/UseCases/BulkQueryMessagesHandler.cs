using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Domain;
using MsgnR.Server.Domain.Messages;
using MsgnR.Server.Domain.Messages.Specs;
using MsgnR.Server.Services.Abstractions.Handlers;
using MsgnR.Server.Services.Conversations.Messages.DTOs;

namespace MsgnR.Server.Services.Conversations.Messages.UseCases;

public class BulkQueryMessagesHandler(IReadRepository<Message> readRepository)
    : BulkQueryHandlerBase<
        Message,
        MessageQuerySpec,
        MessageId,
        ConversationMessageReadModel,
        BulkQueryMessagesDto,
        MessagesQueryResponseDto
    >(readRepository);
