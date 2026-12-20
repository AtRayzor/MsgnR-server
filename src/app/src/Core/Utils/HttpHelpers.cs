using System.Net;

namespace MessageR.Server.Core.Utils;

/// <summary>
/// Extensions members for built-in HTTP types.
/// </summary>
public static class HttpHelpers
{
    extension(HttpStatusCode statusCode)
    {
        /// <summary>
        /// The integer value of the HTTP status code.
        /// </summary>
        public int Value => (int)statusCode;
    }
}
