using MessageR.Server.Core.Utils;

namespace MessageR.Server.Core.Values;

public static class SimpleValueExtensions
{
    extension<T, TValue>(TValue)
        where TValue : ISimpleValue<T>, new()
        where T : notnull
    {
        public static TValue CreateValue(T value) => new() { Value = value };

        public static TValue? CreateValueOrNull(T? value) =>
            value is not null ? new TValue { Value = value } : default;
    }

    extension<TValue>(TValue value)
        where TValue : ISimpleValue<string>, new()
    {
        public bool IsEmpty => value.Value.IsEmpty;

        public bool IsNotEmpty() => !value.IsEmpty;

        public bool IsNullOrEmpty => value is null or { Value: null or { IsEmpty: true } };

        public static TValue Empty => new() { Value = "" };
    }

    extension<TValue>(TValue? value)
        where TValue : struct, IReadOnlySimpleValue<string>
    {
        public bool IsNullOrEmpty => value is null or { Value: null or { IsEmpty: true } };
    }
}
