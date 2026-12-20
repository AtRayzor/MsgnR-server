using MessengeR.Server.Services.Media;

namespace MessageR.Server.Infrastructure.Media;

internal class ImageService(BucketClientFactory bucketClientFactory) : IImageService
{
    private BucketClient BucketClient =>
        field ??= bucketClientFactory.Create(BucketKey.MediaBucket);

    public async Task<string> GetImage(string key)
    {
        await using var responseStream = await BucketClient.Get(key);
        var reader = new StreamReader(responseStream);

        return await reader.ReadToEndAsync();
    }

    public async Task<string?> PutImage(string key, ReadOnlyMemory<char> data, string mimeType)
    {
        var decodedData = await ImageEncoder.DecodeToStream(data);
        await BucketClient.Put(key, decodedData, mimeType);

        return $"{BucketClient.BucketName}/{key}";
    }

    public async Task DeleteAsync(string key) => await BucketClient.Delete(key);
}
