namespace MessengeR.Server.Services.Account.Messaging;

/// <summary>
///  The method used to request email an email to be sent.
/// </summary>
public enum SendEmailRequestMethod
{
    /// <summary>
    ///  Send a request to an email service via REST API
    /// </summary>
    RestApi,

    /// <summary>
    /// Send email using the SMTP protocol
    /// </summary>
    Smtp,
}

/// <summary>
/// Base options configurations for <see cref="IEmailService"/> implementations.
/// </summary>
/// <param name="RequestMethod">The request used.</param>
/// <param name="FromAddress">
/// Default From email address used for outgoing emails.
/// </param>
/// <param name="FromName">
/// Default From display name used for outgoing emails.
/// </param>
public abstract record EmailOptions(
    SendEmailRequestMethod RequestMethod,
    string FromAddress,
    string FromName
);
