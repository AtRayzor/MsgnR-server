using System.Diagnostics.CodeAnalysis;

namespace AppHost.Integrations.Smtp;

public class MailHogResource(string name) : ContainerResource(name), IResourceWithConnectionString
{
    public const string SmtpRefName = "smtp";
    public const string WebUiRefName = "webui";

    [field: AllowNull, MaybeNull]
    // SMTP port
    public EndpointReference SmtpEndpoint => field ??= new(this, SmtpRefName);

    // Web UI port
    public EndpointReference WebUiEndpoint => new(this, WebUiRefName);

    public ReferenceExpression ConnectionStringExpression =>
        ReferenceExpression.Create(
            $"smtp://{SmtpEndpoint.Property(EndpointProperty.Host)}:"
                + $"{SmtpEndpoint.Property(EndpointProperty.Port)}"
        );
}
