namespace MessageR.Server.Infrastructure.Extensions.Upsert;

internal readonly ref struct ResolvedProps
{
    public required string[] ColumnProps { get; init; }
    public required string[] MatchOnProps { get; init; }
    public required string[] InsertProps { get; init; }
    public required string[] UpdateProps { get; init; }
}
