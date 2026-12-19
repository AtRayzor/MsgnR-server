using MessageR.Server.Api.Models.Conversations;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.DTOs;
using MessengeR.Server.Services.Conversations.Messages.DTOs;

namespace MessageR.Server.Api.Mappers;

public static class ReactionMappers
{
    extension(AddMessageReactionCommand model)
    {
        public AddOrUpdateReactionDto ToDto() =>
            new(
                ConversationId.FromBase64(model.Params.ConversationId),
                MessageId.FromBase64(model.Params.MessageId),
                ReactorId.FromBase64(model.Payload.ReactorId),
                ReactionSymbol.CreateValue(model.Payload.Symbol)
            );
    }

    extension(RemoveMessageReactionCommand model)
    {
        public DeleteReactionDto ToDto() =>
            new(
                ConversationId.FromBase64(model.Params.ConversationId),
                MessageId.FromBase64(model.Params.MessageId),
                ReactorId.FromBase64(model.Params.ReactorId)
            );
    }
}