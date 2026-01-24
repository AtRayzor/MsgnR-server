using MessageR.Server.Core.Utils;
using MessengeR.Server.Services;

namespace MessageR.Server.Api.Services;

public class BaseUrlProvider(IHttpContextAccessor accessor) : IBaseUrlProvider
{
    public string Url => field ??= BuildBaseUrl();

    private HttpContext Context =>
        field ??=
            accessor.HttpContext
            ?? throw new InvalidOperationException("HttpContext is not available.");

    private string BuildBaseUrl()
    {
        Span<char> buffer = stackalloc char[64];
        var builder = new StringBuilderLight(buffer);
        builder.Append(Context.Request.Scheme);
        builder.Append("://");
        builder.Append(Context.Request.Host.Value);
        builder.Append('/');
        builder.Append(Context.Request.PathBase);

        return builder.ToString();
    }
}
