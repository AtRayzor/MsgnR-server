namespace MessengeR.Server.Services.Media;

public interface IImageService
{
    public Task<string> GetImage(string key);
    public Task<string?> PutImage(string key, ReadOnlyMemory<char> data, string mimeType);
    public Task DeleteAsync(string key);
}