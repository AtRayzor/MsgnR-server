using MessageR.Server.Core;

namespace MessageR.Server.Domain.UserConversations;

public readonly record struct UserConversationAccountId(Guid Value) : ITypeSafeId<Guid>;
