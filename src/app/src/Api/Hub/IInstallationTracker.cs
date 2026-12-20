using System.Diagnostics.CodeAnalysis;

namespace MessageR.Server.Api.Hub;

public interface IInstallationTracker
{
    bool TryAdd(string connectionId, string installationId);
    bool Remove(string connectionId);

    bool TryRemoveByInstallationId(string installationId);
    
    string? GetInstallationIdOrNull(string connectionId);
    string? GetConnectionIdOrNull(string installationId);

    bool TryGetInstallationId(
        string connectionId,
        [MaybeNullWhen(returnValue: false)] out string installationId
    );

    bool TryGetConnectionId(
        string installationId,
        [MaybeNullWhen(returnValue: false)] out string connectionId
    );

    IEnumerable<string> GetMatchingConnections(IEnumerable<string> connectionIds);
}