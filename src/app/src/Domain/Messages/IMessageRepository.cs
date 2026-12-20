using MessageR.Server.Domain.Conversation;

namespace MessageR.Server.Domain.Messages;

public interface IMessageRepository : IBulkRepository<MessageRoot, MessageId>
{
    public ValueTask<IEnumerable<MessageRoot>> GetAllByConversationId(
        ConversationId conversationId
    );
}