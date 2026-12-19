using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessengeR.Server.Services.Account.Messaging;
using Microsoft.AspNetCore.Http;
using Microsoft.Extensions.Logging;
using RestSharp;
using RestSharp.Authenticators;

namespace MessageR.Server.Infrastructure.Messaging;

internal sealed partial class RestApiEmailService(
    RestApiEmailOptions options,
    ILogger<RestApiEmailService> logger
) : IEmailService<RestApiEmailOptions>
{
    public async Task<SendEmailResult> SendAsync(
        EmailMessage message,
        CancellationToken cancellationToken = default
    )
    {
        LogClientInitialization(options.ApiUrl, options.FromAddress);
        var apiOptions = new RestClientOptions(options.ApiUrl)
        {
            Authenticator = new HttpBasicAuthenticator(options.Username, options.ApiKey),
        };

        try
        {
            var client = new RestClient(apiOptions);
            var request = new RestRequest($"/v3/{options.EmailDomain}/messages", Method.Post)
            {
                AlwaysMultipartFormData = true,
            };

            var from = BuildAddressParameter(options.FromAddress, options.FromName);
            request.AddParameter("from", from);
            var recipients = string.Join(",", message.To.Select(e => e.Value));
            request.AddParameter("to", recipients);
            request.AddParameter("subject", message.Subject.Value);
            var contentParam = message.IsHtml ? "html" : "text";
            request.AddParameter(contentParam, message.Body.Value);
            LogSend(from, recipients);

            if (
                await client.ExecuteAsync(request, cancellationToken) is
                { StatusCode.Value: >= 400 and var statusCode, Content: var errorContent }
            )
            {
                throw new BadHttpRequestException(
                    "The email service's API returned a status code "
                        + $"{statusCode} with message content:\n {errorContent}",
                    500
                );
            }
            LogSuccessfulSubmit();

            return SendEmailResult.Success();
        }
        catch (Exception e)
        {
            LogException(e.Message);

            return new SendEmailResult.FailureResult(e.Message);
        }
    }

    public Task<SendEmailResult> SendAsync(
        IEnumerable<Email> to,
        string subject,
        string body,
        bool isHtml = true,
        CancellationToken cancellationToken = default
    ) =>
        SendAsync(
            new EmailMessage(to, new EmailSubject(subject), new EmailBody(body), isHtml),
            cancellationToken
        );

    private static string BuildAddressParameter(string address, string? name)
    {
        return name is null ? address : BuildParameter(address, name);

        static string BuildParameter(ReadOnlySpan<char> address, ReadOnlySpan<char> name)
        {
            Span<char> buffer = stackalloc char[64];
            var builder = new StringBuilderLight(buffer);
            builder.Append(name);
            builder.Append(" <");
            builder.Append(address);
            builder.Append('>');

            return builder.ToString();
        }
    }

    [LoggerMessage(
        LogLevel.Information,
        "Initializing the API client for URL {url} and email" + " origin address {originAddress}."
    )]
    private partial void LogClientInitialization(string url, string originAddress);

    [LoggerMessage(
        LogLevel.Information,
        "Sending API request to mail service "
            + "with sender \"{sender}\" and recipients \"{recipients}\"."
    )]
    private partial void LogSend(string sender, string recipients);

    [LoggerMessage(
        LogLevel.Information,
        "The message was successfully submitted to the mail service"
    )]
    private partial void LogSuccessfulSubmit();

    [LoggerMessage(
        LogLevel.Error,
        "[RestApiEmailService] failed to submit a request to the mail "
            + "service due to the fallowing error:\n{err}"
    )]
    private partial void LogException(string err);
}
