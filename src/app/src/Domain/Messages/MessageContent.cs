using System.Collections.Immutable;
using MsgnR.Server.Core.Values;

namespace MsgnR.Server.Domain.Messages;

public sealed record MessageContent(
    MessageText Text,
    DateTimeOffset SentAt,
    DateTimeOffset? EditedAt,
    ImmutableArray<MessageReaction> Reactions
);
