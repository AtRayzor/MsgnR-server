using System.Collections.Immutable;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;

namespace MessageR.Server.Domain.Messages;

public sealed record MessageContent(
    MessageText Text,
    DateTimeOffset SentAt,
    DateTimeOffset? EditedAt,
    ImmutableArray<MessageReaction> Reactions
);