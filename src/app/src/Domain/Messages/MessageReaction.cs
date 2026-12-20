using MessageR.Server.Core;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Messages;

public readonly record struct MessageReactionId(Guid Value) : ITypeSafeId<Guid>;

public readonly record struct ReactionSymbol(string Value)
    : ISimpleValue<string>;

public readonly record struct ReactorId(Guid Value) : ITypeSafeId<Guid>;

public sealed record MessageReaction(
    MessageReactionId Id,
    ReactionSymbol Symbol,
    ReactorId ReactorId
) : IEntity<MessageReaction, MessageReactionId>
{
    public MessageReaction Copy()
    {
        return new MessageReaction(this);
    }
}

public static class MessageReactionFactory
{
    extension(MessageReaction)
    {
        public static MessageReaction Create(
            Guid id,
            string symbol,
            Guid reactorId
        ) =>
            new MessageReaction(
                MessageReactionId.Create(id),
                ReactionSymbol.CreateValue(symbol),
                ReactorId.Create(reactorId)
            );
    }
}