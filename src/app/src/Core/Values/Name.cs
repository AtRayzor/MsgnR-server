namespace MessageR.Server.Core.Values;

public readonly record struct Name(string GivenName, string FamilyName)
{
    public static Name Create(string givenName, string familyName) =>
        new Name(givenName, familyName);

    public static Name? CreateOrNull(string? givenName, string? familyName) =>
        givenName is not null && familyName is not null
            ? new Name(givenName, familyName)
            : null;
}
