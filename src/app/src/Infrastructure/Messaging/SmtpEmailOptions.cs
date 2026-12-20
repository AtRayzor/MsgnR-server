using MessengeR.Server.Services.Account.Messaging;

namespace MessageR.Server.Infrastructure.Messaging;

/// <summary>
/// Configuration options for SMTP-based email sending.
/// </summary>
/// <param name="Host">
/// SMTP server hostname or IP. When null/empty,
/// SmtpEmailService logs instead of sending.
/// </param>
/// <param name="Port">
/// SMTP server port. Common ports: 25, 587, 465.
/// </param>
/// <param name="EnableSsl">
/// Whether to enable TLS/SSL for SMTP.
/// </param>
/// <param name="Username">
/// Optional username for SMTP authentication.
/// </param>
/// <param name="Password">
/// Optional password for SMTP authentication.
/// </param>
/// <param name="FromAddress">
/// Default From email address used for outgoing emails.
/// </param>
/// <param name="FromName">
/// Default From display name used for outgoing emails.
/// </param>
public record SmtpEmailOptions(
    string Host,
    int? Port,
    string? Username = null,
    string? Password = null,
    string FromAddress = "noreply@fyxr-it.com",
    string FromName = "Fyxr account services",
    bool EnableSsl = false
) : IEmailOptions
{
    public static SendEmailRequestMethod Method => SendEmailRequestMethod.Smtp;
}
