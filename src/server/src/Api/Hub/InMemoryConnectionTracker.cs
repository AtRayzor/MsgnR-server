using System.Collections;
using System.Collections.Concurrent;
using System.Diagnostics.CodeAnalysis;

namespace MessageR.Server.Api.Hub;

public sealed class InMemoryConnectionTracker : IConnectionTracker
{
    private ConcurrentDictionary<string, string> ConnectionToUser => field ??= [];
    private ConcurrentDictionary<string, string> UserToConnection => field ??= [];

    public bool AddConnection(string userId, string connectionId)
    {
        return UserToConnection.TryAdd(userId, connectionId)
            && ConnectionToUser.TryAdd(connectionId, userId);
    }

    public bool RemoveConnection(string userId, string connectionId)
    {
        return UserToConnection.Remove(userId, out _)
            && ConnectionToUser.Remove(connectionId, out _);
    }

    public bool TryGetUser(string connectionId, [MaybeNullWhen(false)] out string userId)
    {
        return ConnectionToUser.TryGetValue(connectionId, out userId);
    }

    public bool TryGetConnection(string userId, [MaybeNullWhen(false)] out string connectionId)
    {
        return UserToConnection.TryGetValue(userId, out connectionId);
    }

    public bool ContainsConnection(string connectionId)
    {
        return ConnectionToUser.ContainsKey(connectionId);
    }

    public bool ContainsUser(string userId)
    {
        return UserToConnection.ContainsKey(userId);
    }

    public int Count => ConnectionToUser.Count;
}
