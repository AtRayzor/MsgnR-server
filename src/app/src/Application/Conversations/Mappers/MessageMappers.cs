using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.Messages.DTOs;
using MessengeR.Server.Services.Media.Mappers;

namespace MessengeR.Server.Services.Conversations.Mappers;

internal static class MessageMappers
{
    extension(ReactionReadModel readModel)
    {
        public MessageReactionQueryResponseDto ToDto() =>
            new(Symbol: readModel.Symbol, ReactorId: readModel.ReactorId);
    }

    extension(IEnumerable<ReactionReadModel> readModels)
    {
        public IEnumerable<MessageReactionQueryResponseDto> ToDtos() =>
            readModels.Select(rm => rm.ToDto());
    }

    extension(ConversationMessageReadModel readModel)
    {
        public MessagesQueryResponseDto ToDto() =>
            new(
                Id: readModel.Id,
                IdempotencyId: readModel.IdempotencyId,
                ConversationId: readModel.ConversationId,
                Text: readModel.Text,
                SenderId: readModel.SenderId,
                ParentId: readModel.ParentId,
                CommentIds: readModel.CommentIds,
                SenderDisplayName: readModel.SenderDisplayName,
                Photos: readModel.Photos.ToDtos(),
                Reactions: readModel.Reactions.ToDtos(),
                SentAt: readModel.SentAt,
                EditedAt: readModel.EditedAt
            );
    }

    extension(IEnumerable<ConversationMessageReadModel> readModels)
    {
        public IEnumerable<MessagesQueryResponseDto> ToDtos() =>
            readModels.Select(rm => rm.ToDto());
    }
}
