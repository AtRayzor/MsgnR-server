namespace MessageR.Server.Core.Values;

public interface ISimpleValue<T>
{
    T Value { get; init; }
}
