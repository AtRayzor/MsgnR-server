namespace MessageR.Server.Api.Hub;

public interface IGroupTracker
{
    bool AddUserToGroup(string userId, string groupId);
    bool RemoveUserFromGroup(string userId, string groupId);
    IEnumerable<string> GetActiveGroupUsers(string groupId);
    IEnumerable<string> GetUserGroups(string userId);
    bool HasGroupWithUser(string groupId, string userId);
    IEnumerable<string> GetActiveGroupConnections(string groupId);
}
