using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Conversation;

public readonly record struct CommentMessageId(Guid Value) : ITypeSafeId<Guid>;
