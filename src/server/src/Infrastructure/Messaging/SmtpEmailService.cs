using MailKit.Net.Smtp;
using MailKit.Security;
using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessengeR.Server.Services.Account.Messaging;
using Microsoft.Extensions.Logging;
using MimeKit;

namespace MessageR.Server.Infrastructure.Messaging;

internal sealed class SmtpEmailService(SmtpEmailOptions options, ILogger<SmtpEmailService> logger)
    : IEmailService<SmtpEmailOptions>
{
    /// <summary>
    /// Sends an email using a pre-built EmailMessage.
    /// </summary>
    public Task<SendEmailResult> SendAsync(
        EmailMessage message,
        CancellationToken cancellationToken = default
    ) =>
        SendAsync(
            message.To,
            message.Subject.Value,
            message.Body.Value,
            message.IsHtml,
            cancellationToken
        );

    /// <summary>
    /// Sends an email to a single recipient.
    /// </summary>
    public Task<SendEmailResult> SendAsync(
        Email to,
        string subject,
        string body,
        bool isHtml = true,
        CancellationToken cancellationToken = default
    ) => SendAsync([to], subject, body, isHtml, cancellationToken);

    /// <summary>
    /// Sends an email to one or more recipients.
    /// </summary>
    public async Task<SendEmailResult> SendAsync(
        IEnumerable<Email> to,
        string subject,
        string body,
        bool isHtml = true,
        CancellationToken cancellationToken = default
    )
    {
        ArgumentNullException.ThrowIfNull(to);
        ArgumentException.ThrowIfNullOrWhiteSpace(subject);
        ArgumentException.ThrowIfNullOrWhiteSpace(body);

        // Validate recipient addresses
        var recipients = to.ToList();
        if (recipients.Count is 0)
        {
            throw new ArgumentException("At least one recipient must be specified.", nameof(to));
        }

        /*foreach (var email in recipients)
        {
            email.Validate();
        }*/

        // If SMTP host is not configured, log and return successfully (dev-friendly behavior)
        if (options.Host?.IsEmptyOrWhiteSpace is not false)
        {
            logger.LogInformation(
                "[SmtpEmailService] SMTP not configured. Emulating email send. Subject: {Subject}, To: {To}",
                subject,
                string.Join(", ", recipients.Select(r => r.Value))
            );
            logger.LogDebug("Email Body (IsHtml={IsHtml}):\n{Body}", isHtml, body);

            return SendEmailResult.Failure("SMTP not configured.");
        }

        // MapToAccountStatuses MimeMessage
        var message = new MimeMessage();
        message.From.Add(new MailboxAddress(options.FromName, options.FromAddress));
        message.Subject = subject;

        foreach (var r in recipients)
        {
            message.To.Add(MailboxAddress.Parse(r.Value));
        }

        var builder = new BodyBuilder();

        if (isHtml)
        {
            builder.HtmlBody = body;
            builder.TextBody = "Please view this email in a compatible email client.";
        }
        else
        {
            builder.TextBody = body;
        }

        message.Body = builder.ToMessageBody();

        using var client = new SmtpClient();

        try
        {
            // Connect to the SMTP server
            var secureSocketOptions = options.EnableSsl
                ? SecureSocketOptions.StartTls
                : SecureSocketOptions.None;

            await client.ConnectAsync(
                options.Host,
                options.Port ?? 1025,
                secureSocketOptions,
                cancellationToken
            );

            // Authenticate if credentials are provided
            if (options.Username is { IsEmptyOrWhiteSpace: false } username)
            {
                await client.AuthenticateAsync(username, options.Password, cancellationToken);
            }

            // Send the message
            await client.SendAsync(message, cancellationToken);

            logger.LogInformation(
                "[SmtpEmailService] Email sent. Subject: {Subject}, To: {To}",
                subject,
                string.Join(", ", recipients.Select(r => r.Value))
            );

            await client.DisconnectAsync(true, cancellationToken);

            return SendEmailResult.Success();
        }
        catch (Exception ex)
        {
            logger.LogError(
                ex,
                "[SmtpEmailService] Failed to send email to {To}.",
                string.Join(", ", recipients.Select(r => r.Value))
            );
            return SendEmailResult.Failure(ex.Message);
        }
    }
}
