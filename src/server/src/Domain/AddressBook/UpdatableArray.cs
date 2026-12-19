using System.Collections;
using System.Collections.Immutable;
using System.Runtime.CompilerServices;

namespace MessageR.Server.Domain.AddressBook;

public static class UpdatableArray
{
    public static UpdatableArray<T> Create<T>(ReadOnlySpan<T> span) => new(span);
}

[CollectionBuilder(typeof(UpdatableArray), nameof(UpdatableArray.Create))]
public readonly struct UpdatableArray<T> : IEnumerable<T>
{
    private readonly ImmutableArray<T> _innerArray;
    public ImmutableArray<T> ToBeAdded { get; }

    public ImmutableArray<T> ToBeRemoved { get; }

    internal UpdatableArray(ReadOnlySpan<T> span)
        : this([.. span], [], []) { }

    private UpdatableArray(
        ImmutableArray<T> current,
        ImmutableArray<T> @new,
        ImmutableArray<T> remove
    )
    {
        _innerArray = current;
        ToBeAdded = @new;
        ToBeRemoved = remove;
    }

    public UpdatableArray<T> AddNew(T item) => new(_innerArray, ToBeAdded.Add(item), ToBeRemoved);

    public UpdatableArray<T> Remove(T item) => new(_innerArray, ToBeAdded, ToBeRemoved.Add(item));

    public UpdatableArray<T> ReplaceToBeAdded(ImmutableArray<T> replaceWith) =>
        new(_innerArray, replaceWith, ToBeRemoved);

    public UpdatableArray<T> ReplaceToBeRemoved(ImmutableArray<T> replaceWith) =>
        new(_innerArray, ToBeAdded, replaceWith);

    public UpdatableArray<T> Update() => UpdateUniqueBy(item => item);

    public UpdatableArray<T> UpdateUniqueBy<TKey>(Func<T, TKey> selector)
    {
        var updated = UpdateInnerUniqueBy(selector);
        return new UpdatableArray<T>(updated, [], []);
    }

    private ImmutableArray<T> UpdateInnerUniqueBy<TKey>(Func<T, TKey> selector) =>
        [
            .. _innerArray
                .AddRange(ToBeAdded)
                .RemoveRange(ToBeRemoved)
                .GroupBy(selector)
                .Select(g => g.First()),
        ];

    public IEnumerator<T> GetEnumerator() =>
        UpdateInnerUniqueBy(i => i).AsEnumerable().GetEnumerator();

    IEnumerator IEnumerable.GetEnumerator()
    {
        return GetEnumerator();
    }
}
