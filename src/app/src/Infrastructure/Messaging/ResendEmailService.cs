using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessengeR.Server.Services.Account.Messaging;
using MessengeR.Server.Services.Result;
using Microsoft.Extensions.Logging;
using Resend;
using EmailMessage = MessengeR.Server.Services.Account.Messaging.EmailMessage;
using ResendEmailAddress = Resend.EmailAddress;
using ResendEmailMessage = Resend.EmailMessage;

namespace MessageR.Server.Infrastructure.Messaging;

public class ResendEmailService(ResendEmailOptions options, ILogger<ResendEmailService> logger)
    : IEmailService<ResendEmailOptions>
{
    private IResend Client => field ??= ResendClient.Create(options.ApiKey);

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

    public async Task<SendEmailResult> SendAsync(
        IEnumerable<Email> to,
        string subject,
        string body,
        bool isHtml = true,
        CancellationToken cancellationToken = default
    )
    {
        logger.LogInformation("Sending emails from '{from}'.", options.FromAddress);

        EmailAddressList toArray = [.. to.Select(static t => ResendEmailAddress.Parse(t.Value))];
        var message = new ResendEmailMessage
        {
            From = options.FromAddress,
            To = toArray,
            Subject = subject,
            HtmlBody = body,
        };

        return await Client.EmailSendAsync(message, cancellationToken) is { Success: false }
            ? SendEmailResult.Success()
            : SendEmailResult
                .Failure(
                    $"An error occurred while trying to send emails from {options.FromAddress}."
                )
                .Also(failure =>
                    logger.LogInformation(
                        "{}",
                        ((SendEmailResult.FailureResult)failure).ErrorMessage
                    )
                );
    }
}
