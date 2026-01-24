using Microsoft.EntityFrameworkCore.Metadata;

namespace Fyxr.Server.Infrastructure.Extensions.Upsert;

internal readonly ref struct EntityInfo
{
    public required ReadOnlySpan<char> TableName { get; init; }
    public required ReadOnlySpan<char> Schema { get; init; }
    public required IProperty[] Properties { get; init; }
    public required IReadOnlyDictionary<
        string,
        string
    > PropertyColumnMap { get; init; }
}
