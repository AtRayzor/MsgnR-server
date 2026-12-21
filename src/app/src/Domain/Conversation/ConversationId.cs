using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Conversation;

public readonly record struct ConversationId(Guid Value) : ITypeSafeId<Guid>;
