using System.Text.Json.Serialization;

namespace MessageR.Server.Core.Accounts;

[JsonConverter(typeof(JsonStringEnumConverter))]
public enum UserRole
{
    SuperUser,
    Admin,
    Customer,
}

public static class RoleExtensions
{
    extension(UserRole)
    {
        public static UserRole[] AllRoles => AllRolesArray;

        public static string[] AllRoleNames => AllRoleNamesArray;
    }

    private static UserRole[] AllRolesArray =>
        field ??= [UserRole.SuperUser, UserRole.Admin, UserRole.Customer];

    private static string[] AllRoleNamesArray =>
        field ??= [.. AllRolesArray.Select(r => r.ToString())];
}
