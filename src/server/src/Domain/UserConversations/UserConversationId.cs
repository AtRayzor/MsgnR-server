using MessageR.Server.Core;

namespace MessageR.Server.Domain.UserConversations;

public readonly record struct UserConversationId(Guid Value) : ITypeSafeId<Guid>;
