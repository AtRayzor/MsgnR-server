namespace MessageR.Server.Api.Startup.Tasks;

public sealed record TestUserOptions(IEnumerable<TestUserOptionsItem> Items)
{
    public const string TestUsersSection = "TestUsers";
};

public sealed class TestUserOptionsItem
{
    public required string Email { get; set; }
    public required string Password { get; set; }
    public required string GivenName { get; set; }
    public required string FamilyName { get; set; }
    public required string DisplayName { get; set; }
    public required string Birthdate { get; set; }
    public string? PhoneNumber { get; set; }
}
