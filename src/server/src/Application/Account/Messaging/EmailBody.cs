namespace MessengeR.Server.Services.Account.Messaging;

/// <summary>
/// Represents the body content of an email message.
/// </summary>
public readonly record struct EmailBody
{
    /// <summary>
    /// Initializes a new instance of the <see cref="EmailBody"/> struct.
    /// </summary>
    /// <param name="value">The email body content.</param>
    public EmailBody(string value)
    {
        Value = value;
    }

    /// <summary>
    /// Gets the email body content.
    /// </summary>
    public string Value { get; init; }

    /// <summary>
    /// Creates a new <see cref="EmailBody"/> instance from the provided string.
    /// </summary>
    /// <param name="body">The email body content.</param>
    /// <returns>A new <see cref="EmailBody"/> instance.</returns>
    public static EmailBody Create(string body) => new(body);
}
