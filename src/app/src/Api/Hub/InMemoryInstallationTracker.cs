using System.Collections.Concurrent;
using System.Diagnostics.CodeAnalysis;

namespace MessageR.Server.Api.Hub;

internal sealed class InMemoryInstallationTracker : IInstallationTracker
{
    private ConcurrentDictionary<string, string> ConnectionIdToInstallationIdMap => field ??= [];

    private ConcurrentDictionary<string, string> InstallationIdToConnectionIdMap => field ??= [];

    private Lock Lock => field ??= new();

    public bool TryAdd(string connectionId, string installationId) =>
        ConnectionIdToInstallationIdMap.TryAdd(connectionId, installationId)
        && InstallationIdToConnectionIdMap.TryAdd(installationId, connectionId);

    public bool Remove(string connectionId) =>
        ConnectionIdToInstallationIdMap.TryRemove(connectionId, out var installationId)
        && InstallationIdToConnectionIdMap.TryRemove(installationId, out _);

    public bool TryRemoveByInstallationId(string installationId) =>
        InstallationIdToConnectionIdMap.TryRemove(
            installationId,
            out var connectionId
        )
        && ConnectionIdToInstallationIdMap.TryRemove(connectionId, out _);

    public string? GetInstallationIdOrNull(string connectionId) =>
        ConnectionIdToInstallationIdMap.GetValueOrDefault(connectionId);

    public string? GetConnectionIdOrNull(string installationId) =>
        InstallationIdToConnectionIdMap.GetValueOrDefault(installationId);

    public bool TryGetInstallationId(
        string connectionId,
        [MaybeNullWhen(returnValue: false)] out string installationId
    )
    {
        installationId = GetInstallationIdOrNull(connectionId);

        return installationId is not null;
    }

    public bool TryGetConnectionId(
        string installationId,
        [MaybeNullWhen(returnValue: false)] out string connectionId
    )
    {
        connectionId = GetConnectionIdOrNull(installationId);

        return connectionId is not null;
    }

    public IEnumerable<string> GetMatchingConnections(IEnumerable<string> installationIds) =>
        from pair in InstallationIdToConnectionIdMap
        join id in installationIds on pair.Key equals id
        select pair.Value;
}