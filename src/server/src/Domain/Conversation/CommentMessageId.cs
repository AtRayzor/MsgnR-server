using MessageR.Server.Core;

namespace MessageR.Server.Domain.Conversation;

public readonly record struct CommentMessageId(Guid Value) : ITypeSafeId<Guid>;