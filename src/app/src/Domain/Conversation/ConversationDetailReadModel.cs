using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions;

namespace MsgnR.Server.Domain.Conversation;

public sealed record ConversationDetailReadModel(
    ConversationId Id,
    ConversationOwnerId OwnerId,
    GroupId GroupId,
    GroupName GroupName,
    FallbackColor? FallbackColor,
    GroupMemberId[] MemberIds,
    ConversationMessageId[] MessageIds
) : BulkQueryReadModel, IBulkQueryReadModel<ConversationId>;
