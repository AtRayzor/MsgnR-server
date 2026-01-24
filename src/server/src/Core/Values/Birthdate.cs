namespace MessageR.Server.Core.Values;

public sealed record Birthdate(DateOnly Value) : ISimpleValue<DateOnly>
{
    public static Birthdate Parse(string dateString)
    {
        var date = DateOnly.Parse(dateString);

        return new Birthdate(date);
    }
}
