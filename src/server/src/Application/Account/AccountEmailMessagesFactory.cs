using MessageR.Server.Core.Utils;
using MessageR.Server.Core.Values;
using MessageR.Server.Tools.EmailUtils;
using MessengeR.Server.Services.Account.Messaging;
using MessengeR.Server.Services.Utils;

namespace MessengeR.Server.Services.Account;

public sealed class AccountEmailMessagesFactory(
    IEmailMessageGenerator messageGenerator,
    IBaseUrlProvider baseUrlProvider
)
{
    public async Task<EmailMessage> CreateEmailConfirmationMessageAsync(Email email, string code)
    {
        var link = BuildConfirmationLink(AccountEmailMessageKind.Verification, email, code);

        if (
            await messageGenerator.GenerateAsync(new VerifyAccountMessageModel(link))
            is not { } message
        )
        {
            throw new InvalidOperationException("Failed to generate email confirmation message.");
        }

        const string subject = "Confirm your Fyxr account";
        return EmailMessage.Create(email, subject, message, true);
    }

    public async Task<EmailMessage> GeneratePasswordResetMessageAsync(Email email, string code)
    {
        var link = BuildConfirmationLink(AccountEmailMessageKind.Verification, email, code);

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
        string code
    )
    {
        Span<char> buffer = stackalloc char[256];
        var builder = new StringBuilderLight(buffer);
        builder.Append(baseUrlProvider.Url);
        builder.Append("api/v1/accounts/messages/confirmation/");
        builder.Append(messageKind.ToString().ToLower());
        builder.Append('?');
        builder.Append("email=");
        builder.Append(email.UrlEcode());
        builder.Append('&');
        builder.Append("code=");
        builder.Append(Base64Encoding.ToUrlSafeBase64(code));

        return builder.ToString();
    }
}
