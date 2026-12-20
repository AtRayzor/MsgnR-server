using System.Net;
using MessageR.Server.Core.Values;

namespace MessengeR.Server.Services.Utils;

public static class UrlEncodingHelpers
{
    extension(Email email)
    {
        public string UrlEcode() => WebUtility.UrlEncode(email.Value);
    }
}
