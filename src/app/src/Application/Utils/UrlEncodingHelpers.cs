using System.Net;
using MsgnR.Server.Core.Values;

namespace MsgnR.Server.Services.Utils;

public static class UrlEncodingHelpers
{
    extension(Email email)
    {
        public string UrlEcode() => WebUtility.UrlEncode(email.Value);
    }
}
