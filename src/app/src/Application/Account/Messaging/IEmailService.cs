using MessageR.Server.Core.Values;

namespace MessengeR.Server.Services.Account.Messaging;

/// <summary>
/// Sends emails using SMTP. Falls back to logging when SMTP is not configured.
/// </summary>
public interface IEmailService
{
    /// <summary>
    /// Sends an email to a single recipient.
    /// </summary>
    public Task<SendEmailResult> SendAsync(
        EmailMessage message,
        CancellationToken cancellationToken = default
    );

    /// <summary>
    /// Sends an email to one or more recipients.
    /// </summary>
    public Task<SendEmailResult> SendAsync(
        IEnumerable<Email> to,
        string subject,
        string body,
        bool isHtml = true,
        CancellationToken cancellationToken = default
    );
}

public interface IEmailService<TOptions> : IEmailService
    where TOptions : IEmailOptions;
