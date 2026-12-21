using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Conversation;

public readonly record struct ConversationOwnerId(Guid Value) : ITypeSafeId<Guid>;
