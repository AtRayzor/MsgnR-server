namespace MessageR.Server.Core.Values;

public static class SimpleValueExtensions
{
    extension<T, TValue>(TValue)
        where TValue : ISimpleValue<T>, new()
        where T : notnull
    {
        public static TValue CreateValue(T value) => new() { Value = value };
    }
}
