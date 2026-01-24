namespace MessengeR.Server.Services.Account.Messaging;

/// <summary>
/// Represents the subject line of an email message.
/// </summary>
public readonly record struct EmailSubject
{
    /// <summary>
    /// Initializes a new instance of the <see cref="EmailSubject"/> struct.
    /// </summary>
    /// <param name="value">The email subject text.</param>
    public EmailSubject(string value)
    {
        Value = value;
    }

    /// <summary>
    /// Gets the email subject text.
    /// </summary>
    public string Value { get; init; }

    /// <summary>
    /// Creates a new <see cref="EmailSubject"/> instance from the provided string.
    /// </summary>
    /// <param name="subject">The email subject text.</param>
    /// <returns>A new <see cref="EmailSubject"/> instance.</returns>
    public static EmailSubject Create(string subject) => new(subject);
}
