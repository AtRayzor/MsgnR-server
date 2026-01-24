namespace MessageR.Server.Startup;

public sealed record SuperUserOptions(
    string Email,
    string Password,
    string GivenName,
    string FamilyName,
    string DisplayName,
    string Birthdate
)
{
    public const string SuperUserSection = "SuperUser";
}
