using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Tools.EmailUtils;
using MessengeR.Server.Services.Account.Messaging;
using MessengeR.Server.Services.Utils;

namespace MessengeR.Server.Services.Account;

public sealed class AccountEmailMessagesFactory(
    IEmailMessageGenerator messageGenerator,
    IUrlsProvider urlsProvider
)
{
    public async Task<EmailMessage> CreateEmailConfirmationMessageAsync(
        Email email,
        AppInstallationClientId clientId,
        AccountVerificationRequiredNotificationReason reason,
        string code
    )
    {
        var link = BuildConfirmationLink(
            AccountEmailMessageKind.AccountVerification,
            email,
            clientId,
            code,
            reason.ToString()
        );

        if (
            await messageGenerator.GenerateAsync(new VerifyAccountMessageModel(link))
            is not { } message
        )
        {
            throw new InvalidOperationException("Failed to generate email confirmation message.");
        }

        const string subject = "Confirm your MessageR account";
        return EmailMessage.Create(email, subject, message, true);
    }

    public async Task<EmailMessage> GeneratePasswordResetMessageAsync(
        Email email,
        AppInstallationClientId clientId,
        string code
    )
    {
        var link = BuildConfirmationLink(
            AccountEmailMessageKind.AccountVerification,
            email,
            clientId,
            code
        );

        if (
            await messageGenerator.GenerateAsync(new ResetPasswordMessageModel(link))
            is not { } message
        )
        {
            throw new InvalidOperationException("Failed to generate email confirmation message.");
        }

        const string subject = "Reset your Fyxr password";
        return EmailMessage.Create(email, subject, message, true);
    }

    private string BuildConfirmationLink(
        AccountEmailMessageKind messageKind,
        Email email,
        AppInstallationClientId clientId,
        string code,
        string? reason = null
    )
    {
        Span<char> buffer = stackalloc char[256];
        var builder = new StringBuilderLight(buffer);
        builder.Append(urlsProvider.AuthUrl);
        builder.Append("/email/verification");
        builder.Append('?');
        builder.Append("kind=");
        builder.Append(messageKind.ToString().ToLowerInvariant());
        builder.Append('&');
        builder.Append("email=");
        builder.Append(email.UrlEcode());
        builder.Append('&');
        builder.Append("code=");
        builder.Append(Base64Encoding.ToUrlSafeBase64(code));
        builder.Append('&');
        builder.Append("cid=");
        builder.Append(clientId.Value);

        if (reason is not null)
        {
            builder.Append('&');
            builder.Append("reason=");
            builder.Append(reason);
        }

        return builder.ToString();
    }

    private string BuildApiUrl()
    {
        Span<char> buffer = stackalloc char[64];
        var builder = new StringBuilderLight(buffer);
        builder.Append(urlsProvider.BaseUrl);
        builder.Append("/accounts/messages/action:confirm");

        return builder.ToString();
    }
}
