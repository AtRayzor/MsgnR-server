using System.Diagnostics.CodeAnalysis;

namespace MessageR.Server.Api.Auth;

public static class AuthCookieHelpers
{
    private const string RefreshCookieKey = "message-r-refresh-token";
    private const string RegistrationDataCookieKey = "message-r-registration-data";
    private const string SignInDataCookieKey = "message-r-sign-in-data";
    extension(IResponseCookies cookies)
    {
        public void AppendRefreshToken(string refreshToken) =>
            AppendHttpOnlyCookie(cookies, RefreshCookieKey, refreshToken);

        public void DeleteRefreshToken() => DeleteHttpOnlyCookie(cookies, RefreshCookieKey);

        public void AppendSignInDataCookie(string encodedData) =>
            AppendHttpOnlyCookie(cookies, SignInDataCookieKey, encodedData);

        public void DeleteSignInDataCookie() =>
            DeleteHttpOnlyCookie(cookies, RegistrationDataCookieKey);

        public void AppendRegistrationDataCookie(string encodedData) =>
            AppendHttpOnlyCookie(cookies, RegistrationDataCookieKey, encodedData);

        public void DeleteRegistrationDataCookie() =>
            DeleteHttpOnlyCookie(cookies, RegistrationDataCookieKey);
    }

    extension(IRequestCookieCollection cookies)
    {
        public bool TryGetRefreshTokenValue([MaybeNullWhen(returnValue: false)] out string value) =>
            cookies.TryGetValue(RefreshCookieKey, out value);

        public bool TryGetRegistrationDataCookieValue(
            [MaybeNullWhen(returnValue: false)] out string value
        ) => cookies.TryGetValue(RegistrationDataCookieKey, out value);

        public bool TryGetSignInnDataCookieValue(
            [MaybeNullWhen(returnValue: false)] out string value
        ) => cookies.TryGetValue(SignInDataCookieKey, out value);
    }

    private static void AppendHttpOnlyCookie(
        IResponseCookies cookies,
        string name,
        string content,
        DateTime? expires = null,
        bool isEssential = true
    )
    {
        var options = new CookieOptions
        {
            SameSite = SameSiteMode.Strict,
            HttpOnly = true,
            Expires = expires ?? DateTime.UtcNow + TimeSpan.FromHours(1),
            Secure = true,
            IsEssential = isEssential,
        };

        cookies.Append(name, content, options);
    }

    private static void DeleteHttpOnlyCookie(
        IResponseCookies cookies,
        string name,
        bool isEssential = true
    )
    {
        var options = new CookieOptions
        {
            SameSite = SameSiteMode.Strict,
            HttpOnly = true,
            Expires = DateTimeOffset.UtcNow - TimeSpan.FromHours(1),
            Secure = true,
            IsEssential = isEssential,
        };

        cookies.Append(name, "", options);
    }
}
