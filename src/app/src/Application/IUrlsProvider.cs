namespace MessengeR.Server.Services;

public interface IUrlsProvider
{
    string BaseUrl { get; }

    string AuthUrl { get; }
}
