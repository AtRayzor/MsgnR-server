namespace MessageR.Server.Domain.Conversation;

public interface IConversationRepository : IRepository<ConversationRoot, ConversationId>
{
    public ValueTask<ConversationRoot?> TryGetTwoPartyConversationAsync(
        GroupMemberId memberId0,
        GroupMemberId memberId1
    );
}
