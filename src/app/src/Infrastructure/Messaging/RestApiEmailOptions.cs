using MessengeR.Server.Services.Account.Messaging;

namespace MessageR.Server.Infrastructure.Messaging;

/// <summary>
///
/// </summary>
/// <param name="ApiUrl">The API URL for the email service.</param>
/// <param name="EmailDomain">Email domain to send the emails from.</param>
/// <param name="ApiKey">API authentication key.</param>
/// <param name="Username">Username for API authentication.</param>
/// <param name="FromAddress">
/// Default From email address used for outgoing emails.
/// </param>
/// <param name="FromName">
/// Default From display name used for outgoing emails.
/// </param>
public record RestApiEmailOptions(
    string ApiUrl,
    string EmailDomain,
    string ApiKey,
    string Username,
    string FromAddress,
    string FromName
) : IEmailOptions
{
    public static SendEmailRequestMethod Method => SendEmailRequestMethod.RestApi;
}
