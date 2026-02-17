using MessageR.Server.Core;

namespace MessageR.Server.Domain.Conversation;

public readonly record struct ConversationOwnerId(Guid Value) : ITypeSafeId<Guid>;
