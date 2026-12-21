using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Conversation;

public readonly record struct ConversationMessageId(Guid Value) : ITypeSafeId<Guid>;
