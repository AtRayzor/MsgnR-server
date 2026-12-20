namespace MessageR.Server.Core.Values;

public interface IReadOnlySimpleValue<out T>
{
    T Value { get; }
}

public interface ISimpleValue<T> : IReadOnlySimpleValue<T>
{
    new T Value { get; init; }
}
