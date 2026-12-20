namespace MessageR.Server.Api.Startup.Tasks;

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
