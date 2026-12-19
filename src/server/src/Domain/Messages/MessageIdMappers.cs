using MessageR.Server.Core;
using MessageR.Server.Domain.Conversation;

namespace MessageR.Server.Domain.Messages;

public static class MessageIdMappers
{
    extension(ConversationMessageId messageId)
    {
        public MessageId ToMessageId() => new(messageId.Value);
    }

    extension(MessageId messageId)
    {
        public CommentParentId ToCommentParentId() =>
            CommentParentId.Create(messageId.Value);
    }

    extension(CommentParentId commentParentId)
    {
        public MessageId ToMessageId() =>
            MessageId.Create(commentParentId.Value);
    }
}