using MsgnR.Server.Core.Values;

namespace MsgnR.Server.Domain.Conversation;

public readonly record struct GroupName(string Value) : ISimpleValue<string>;
