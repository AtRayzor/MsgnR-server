using MessageR.Server.Core.Values;

namespace MessengeR.Server.Services.Account.Messaging;

/// <summary>
/// Represents an email message with recipients, subject, body, and formatting options.
/// </summary>
public sealed record EmailMessage
{
    /// <summary>
    /// Initializes a new instance of the <see cref="EmailMessage"/> record.
    /// </summary>
    /// <param name="to">The collection of recipient email addresses.</param>
    /// <param name="subject">The email subject.</param>
    /// <param name="body">The email body.</param>
    /// <param name="isHtml">Whether the body content is HTML.</param>
    public EmailMessage(IEnumerable<Email> to, EmailSubject subject, EmailBody body, bool isHtml)
    {
        To = (to as IReadOnlyList<Email>) ?? to.ToArray();
        Subject = subject;
        Body = body;
        IsHtml = isHtml;
    }

    /// <summary>
    /// Gets the collection of recipient email addresses.
    /// </summary>
    public IReadOnlyList<Email> To { get; init; }

    /// <summary>
    /// Gets the email subject.
    /// </summary>
    public EmailSubject Subject { get; init; }

    /// <summary>
    /// Gets the email body.
    /// </summary>
    public EmailBody Body { get; init; }

    /// <summary>
    /// Gets a value indicating whether the body content is HTML.
    /// </summary>
    public bool IsHtml { get; init; }

    /// <summary>
    /// Creates a new <see cref="EmailMessage"/> for a single recipient.
    /// </summary>
    /// <param name="to">The recipient email address.</param>
    /// <param name="subject">The subject text.</param>
    /// <param name="body">The body text.</param>
    /// <param name="isHtml">Whether the body is HTML.</param>
    /// <returns>A new <see cref="EmailMessage"/>.</returns>
    public static EmailMessage Create(Email to, string subject, string body, bool isHtml) =>
        Create([to], subject, body, isHtml);

    /// <summary>
    /// Creates a new <see cref="EmailMessage"/> for a single recipient from a string address.
    /// </summary>
    /// <param name="to">The recipient email address.</param>
    /// <param name="subject">The subject text.</param>
    /// <param name="body">The body text.</param>
    /// <param name="isHtml">Whether the body is HTML.</param>
    /// <returns>A new <see cref="EmailMessage"/>.</returns>
    public static EmailMessage Create(string to, string subject, string body, bool isHtml) =>
        Create([to], subject, body, isHtml);

    /// <summary>
    /// Creates a new <see cref="EmailMessage"/> for multiple recipients from string addresses.
    /// </summary>
    /// <param name="to">The recipient email addresses.</param>
    /// <param name="subject">The subject text.</param>
    /// <param name="body">The body text.</param>
    /// <param name="isHtml">Whether the body is HTML.</param>
    /// <returns>A new <see cref="EmailMessage"/>.</returns>
    public static EmailMessage Create(
        IEnumerable<string> to,
        string subject,
        string body,
        bool isHtml
    ) => Create(to.Select(static e => Email.CreateValue(e)), subject, body, isHtml);

    /// <summary>
    /// Creates a new <see cref="EmailMessage"/> for one or more recipients.
    /// </summary>
    /// <param name="to">The recipient email addresses.</param>
    /// <param name="subject">The subject text.</param>
    /// <param name="body">The body text.</param>
    /// <param name="isHtml">Whether the body is HTML.</param>
    /// <returns>A new <see cref="EmailMessage"/>.</returns>
    public static EmailMessage Create(
        IEnumerable<Email> to,
        string subject,
        string body,
        bool isHtml
    ) => new(to, EmailSubject.Create(subject), EmailBody.Create(body), isHtml);
}
