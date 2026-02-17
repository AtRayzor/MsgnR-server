using MessageR.Server.Core;

namespace MessageR.Server.Domain.Conversation;

public readonly record struct ConversationMessageId(Guid Value) : ITypeSafeId<Guid>;
