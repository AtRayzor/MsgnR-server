namespace MessageR.Server.Core.Values;

public readonly record struct ImageData(ReadOnlyMemory<char> Value)
    : ISimpleValue<ReadOnlyMemory<char>>
{
    public static ImageData FromString(string data) =>
        ImageData.CreateValue(data.AsMemory());
}
