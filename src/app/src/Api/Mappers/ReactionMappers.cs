using MsgnR.Server.Api.Models.Conversations;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Messages;
using MsgnR.Server.Services.Conversations.Messages.DTOs;

namespace MsgnR.Server.Api.Mappers;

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
