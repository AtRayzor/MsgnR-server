using MsgnR.Server.Domain.Conversation;

namespace MsgnR.Server.Domain.Messages;

public interface IMessageRepository : IBulkRepository<MessageRoot, MessageId>
{
    public ValueTask<IEnumerable<MessageRoot>> GetAllByConversationId(
        ConversationId conversationId
    );
}
