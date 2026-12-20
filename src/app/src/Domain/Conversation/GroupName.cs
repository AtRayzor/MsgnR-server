using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Conversation;

public readonly record struct GroupName(string Value) : ISimpleValue<string>;
