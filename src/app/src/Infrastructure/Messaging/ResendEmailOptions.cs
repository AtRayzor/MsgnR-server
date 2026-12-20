using MessengeR.Server.Services.Account.Messaging;

namespace MessageR.Server.Infrastructure.Messaging;

public record ResendEmailOptions(string FromAddress, string FromName, string ApiKey) : IEmailOptions
{
    public static SendEmailRequestMethod Method => SendEmailRequestMethod.Resend;
}
