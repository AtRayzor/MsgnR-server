using System.Collections.Immutable;

namespace MessageR.Server.Api.Hub;

public class InMemoryGroupTracker(IConnectionTracker connectionTracker) : IGroupTracker
{
    private Dictionary<string, List<string>> GroupMemberMap => field ??= [];

    public bool AddUserToGroup(string userId, string groupId)
    {
        if (!GroupMemberMap.TryGetValue(groupId, out var memberIds))
        {
            return GroupMemberMap.TryAdd(groupId, [userId]);
        }

        if (memberIds.Contains(userId))
        {
            return false;
        }

        memberIds.Add(userId);

        return true;
    }

    public bool RemoveUserFromGroup(string userId, string groupId)
    {
        if (!GroupMemberMap.TryGetValue(groupId, out var memberIds))
        {
            return false;
        }

        memberIds.Remove(userId);

        return true;
    }

    public IEnumerable<string> GetActiveGroupUsers(string groupId)
    {
        var memberIds = GroupMemberMap.TryGetValue(groupId, out var mIds) ? mIds : [];

        return memberIds.Where(connectionTracker.ContainsUser);
    }

    public IEnumerable<string> GetUserGroups(string userId)
    {
        return GroupMemberMap.Where(kvp => kvp.Value.Contains(userId)).Select(kvp => kvp.Key);
    }

    public bool HasGroupWithUser(string groupId, string userId)
    {
        return GroupMemberMap.TryGetValue(groupId, out var memberIds) && memberIds.Contains(userId);
    }

    public IEnumerable<string> GetActiveGroupConnections(string groupId)
    {
        foreach (var memberId in GetActiveGroupUsers(groupId))
        {
            if (!connectionTracker.TryGetConnection(memberId, out var connectionId))
            {
                continue;
            }

            yield return connectionId;
        }
    }
}
