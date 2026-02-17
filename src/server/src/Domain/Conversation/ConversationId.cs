using MessageR.Server.Core;

namespace MessageR.Server.Domain.Conversation;

public readonly record struct ConversationId(Guid Value) : ITypeSafeId<Guid>;
