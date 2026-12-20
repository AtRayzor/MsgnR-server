using MessageR.Server.Core.Utils;
using MessengeR.Server.Services;

namespace MessageR.Server.Api.Services;

public class UrlsProvider(IConfiguration configuration) : IUrlsProvider
{
    public string BaseUrl =>
        field ??= configuration.GetValue<string>("BaseUrl")
            ?? throw new InvalidOperationException("The base URL was never configured.");

    public string AuthUrl =>
        field ??= configuration.GetValue<string>("AuthUrl")
            ?? throw new InvalidOperationException("The base URL was never configured.");
}
