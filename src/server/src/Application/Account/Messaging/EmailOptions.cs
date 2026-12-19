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

    Resend,
}

public interface IEmailOptions
{
    string FromAddress { get; }
    string FromName { get; }

    static virtual SendEmailRequestMethod Method => throw new NotImplementedException();
}
