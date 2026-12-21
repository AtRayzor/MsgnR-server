using MsgnR.Server.Services.Account.Messaging;

namespace MsgnR.Server.Infrastructure.Messaging;

public record ResendEmailOptions(string FromAddress, string FromName, string ApiKey) : IEmailOptions
{
    public static SendEmailRequestMethod Method => SendEmailRequestMethod.Resend;
}
