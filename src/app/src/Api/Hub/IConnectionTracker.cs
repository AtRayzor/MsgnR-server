using System.Diagnostics.CodeAnalysis;

namespace MsgnR.Server.Api.Hub;

public interface IConnectionTracker
{
    bool AddConnection(string userId, string connectionId);
    bool RemoveConnection(string userId, string connectionId);
    bool TryGetUser(string connectionId, [MaybeNullWhen(returnValue: false)] out string userId);
    bool TryGetConnection(
        string userId,
        [MaybeNullWhen(returnValue: false)] out string connectionId
    );
    bool ContainsConnection(string connectionId);
    bool ContainsUser(string userId);
    int Count { get; }
}
